// simple_hook.h —— 自包含 AArch64 inline hook（无第三方依赖）
//
// 实测函数体特征（抖音 40.9.0）：
//   SSL_CTX_set_custom_verify @0x49dac  12 字节: str/str/ret        → 16B 窗口会吃掉下一个函数，禁止
//   SSL_set_custom_verify     @0x49db8  16 字节: ldr/cbz/strb/str   → 刚好 16B，可用但窗口无余量
//   SSL_get_verify_result     @0x50834  36 字节: stp/mov/BL/...     → BL 需重定位
//   vcn_custom_verify_2       @0x1474  732 字节: sub/str/stp/...    → 干净，直接可用
//
// 本实现支持：
//   ① 纯数据指令窗口（str/stp/mov/sub/ldr 非 literal）
//   ② BL 重定位（改 BL 到 trampoline 内 stub，stub 绝对跳到原目标）
//   ③ 明确拒绝：paciasp/pacibsp 打头、ADRP、B/CBZ/TBZ、LDR literal（避免静默出错）
//
// 绝对跳转序列固定 16 字节：LDR X16,#8 ; BR X16 ; <64bit addr>

#pragma once

#include <cstdint>
#include <cstring>
#include <cstdlib>
#include <sys/mman.h>
#include <unistd.h>
#include <android/log.h>

#define SH_TAG "dy-hook"
#define SHLOGI(...) __android_log_print(ANDROID_LOG_INFO, SH_TAG, __VA_ARGS__)
#define SHLOGW(...) __android_log_print(ANDROID_LOG_WARN, SH_TAG, __VA_ARGS__)

namespace simplehook {

constexpr int kPatchSize = 16;

inline void EmitAbsJump(uint8_t *dst, uintptr_t target) {
    const uint32_t ldr_x16_pc8 = 0x58000050u;
    const uint32_t br_x16      = 0xD61F0200u;
    memcpy(dst, &ldr_x16_pc8, 4);
    memcpy(dst + 4, &br_x16, 4);
    memcpy(dst + 8, &target, 8);
}

inline void *AllocExec(size_t size) {
    long page = sysconf(_SC_PAGESIZE);
    size_t rounded = (size + (size_t)page - 1) & ~((size_t)page - 1);
    void *p = mmap(nullptr, rounded, PROT_READ | PROT_WRITE | PROT_EXEC,
                   MAP_PRIVATE | MAP_ANONYMOUS, -1, 0);
    return (p == MAP_FAILED) ? nullptr : p;
}

inline bool SetWritable(void *addr, size_t len, bool enable) {
    long page = sysconf(_SC_PAGESIZE);
    uintptr_t start = (uintptr_t)addr & ~((uintptr_t)page - 1);
    uintptr_t end   = ((uintptr_t)addr + len + (uintptr_t)page - 1) & ~((uintptr_t)page - 1);
    int prot = PROT_READ | PROT_EXEC | (enable ? PROT_WRITE : 0);
    return mprotect((void *)start, end - start, prot) == 0;
}

inline void Flush(void *addr, size_t len) {
    __builtin___clear_cache((char *)addr, (char *)addr + len);
}

inline uint32_t EncodeB(uintptr_t from, uintptr_t to) {
    int64_t off = (int64_t)to - (int64_t)from;
    if (off % 4 != 0) return 0;
    int64_t imm26 = off / 4;
    if (imm26 < -(1LL << 25) || imm26 >= (1LL << 25)) return 0;
    return 0x14000000u | ((uint32_t)imm26 & 0x03FFFFFFu);
}

inline bool IsPcRelative(uint32_t ins) {
    if ((ins & 0x1F000000u) == 0x10000000u) return true;   // ADR/ADRP
    if ((ins & 0x7C000000u) == 0x14000000u) return true;   // B/BL
    if ((ins & 0x7E000000u) == 0x34000000u) return true;   // CBZ/CBNZ
    if ((ins & 0x7E000000u) == 0x36000000u) return true;   // TBZ/TBNZ
    if ((ins & 0x3B000000u) == 0x18000000u) return true;   // LDR literal
    return false;
}

/**
 * 安装 inline hook。
 * @param target     目标函数地址
 * @param replace    替换函数地址
 * @param backup     输出：可直接调用的 trampoline（原函数逻辑）
 * @param minSize    目标函数至少需要的字节数（默认 16；若函数体 < 16 则该 hook 不安全）
 */
inline bool Install(void *target, void *replace, void **backup, size_t minSize = kPatchSize) {
    if (!target || !replace || !backup) return false;
    if (minSize < kPatchSize) return false;

    uint32_t *t = (uint32_t *)target;

    if (t[0] == 0xD503233Fu || t[0] == 0xD503237Fu) {
        SHLOGW("refuse: paciasp/pacibsp at %p", target);
        return false;
    }

    // 检查前 4 条
    for (int i = 0; i < 4; ++i) {
        uint32_t ins = t[i];
        if (!IsPcRelative(ins)) continue;

        bool isBl   = ((ins & 0xFC000000u) == 0x94000000u);
        if (isBl) continue;   // BL 单独重定位

        SHLOGW("refuse: unsupported pc-relative 0x%08X at %p", ins,
               (void *)((uint8_t *)target + i * 4));
        return false;
    }

    uint8_t *tramp = (uint8_t *)AllocExec(128);
    if (!tramp) {
        SHLOGW("AllocExec failed");
        return false;
    }
    memset(tramp, 0, 128);

    uintptr_t trampBase = (uintptr_t)tramp;

    // [0..16) 原 4 条指令
    memcpy(tramp, target, kPatchSize);

    // [32..) BL stub，每个 16 字节
    int stubUsed = 0;
    for (int i = 0; i < 4; ++i) {
        uint32_t ins = t[i];
        if ((ins & 0xFC000000u) != 0x94000000u) continue;

        int32_t imm26 = (int32_t)(ins & 0x03FFFFFFu);
        if (imm26 & 0x02000000) imm26 |= (int32_t)0xF0000000;
        uintptr_t origin = (uintptr_t)((uint8_t *)target + i * 4);
        uintptr_t blTarget = (uintptr_t)((int64_t)origin + (int64_t)imm26 * 4);

        if (stubUsed >= 6) {
            SHLOGW("too many BL");
            munmap(tramp, 128);
            return false;
        }
        uint8_t *stub = tramp + 32 + stubUsed * 16;
        EmitAbsJump(stub, blTarget);
        ++stubUsed;

        uintptr_t patchSite = trampBase + i * 4;
        uint32_t newBl = EncodeB(patchSite, (uintptr_t)stub);
        if (newBl == 0) {
            SHLOGW("BL stub out of range");
            munmap(tramp, 128);
            return false;
        }
        memcpy(tramp + i * 4, &newBl, 4);
        SHLOGI("reloc BL@%p -> stub -> %p",
               (void *)((uint8_t *)target + i * 4), (void *)blTarget);
    }

    // [16..32) 跳回 target+16
    EmitAbsJump(tramp + kPatchSize, (uintptr_t)((uint8_t *)target + kPatchSize));

    Flush(tramp, 128);
    mprotect(tramp, 128, PROT_READ | PROT_EXEC);

    if (!SetWritable(target, kPatchSize, true)) {
        SHLOGW("mprotect target failed: %p", target);
        munmap(tramp, 128);
        return false;
    }
    EmitAbsJump((uint8_t *)target, (uintptr_t)replace);
    Flush(target, kPatchSize);
    SetWritable(target, kPatchSize, false);

    *backup = tramp;
    SHLOGI("hooked %p -> %p (tramp %p)", target, replace, tramp);
    return true;
}

}  // namespace simplehook