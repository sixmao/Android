// dy_capture_ssl.cpp —— 抖音 40.9.0 抓包解钉（LSPosed 模块，纯动态 hook，不改 APK）
//
// 四层校验（全部 dex + SO 实测）：
//
//   层1 libttboringssl.so
//     SSL_CTX_set_custom_verify @0x49dac  12B  str/str/ret         ← 太短，禁止 inline
//     SSL_set_custom_verify     @0x49db8  16B  ldr/cbz/strb/str    ← 刚好，可 hook
//     SSL_get_verify_result     @0x50834  36B  stp/mov/BL/...      ← BL 重定位后 hook
//     SSL_get_SSL_CTX           @0x4a638  8B   ldr x0,[x0,#0x68]   ← 已导出，不 hook
//
//   层2 libttmverify.so
//     vcn_custom_verify_2       @0x1474  732B  sub/str/stp/...     ← 干净，直接 hook
//
//   层3 Java doVerify × 3 类                          ← 见 CaptureHookMain.java
//   层4 AndroidCertVerifyResult.getStatus × 4 类      ← 见 CaptureHookMain.java（最终出口）
//
// 关键约束：
//   ① 不 hook libsscronet CertVerifyProc（paciasp 虚函数，A15 必崩）
//   ② per-CTX 保存原 cb，必须调原 cb，retry(2) 原样返回
//   ③ kSslCtxOff = 0x68（SSL_get_SSL_CTX @0x4a638 实证）
//   ④ 40.9.0 自带 libshadowhook.so，用自研 simple_hook 避开
//   ⑤ native_init 返回 nullptr，不注册 so 加载回调

#include <atomic>
#include <cstring>
#include <cstdint>
#include <cstdlib>
#include <dlfcn.h>
#include <mutex>
#include <pthread.h>
#include <unistd.h>
#include <unordered_map>
#include <android/log.h>
#include <jni.h>

// ============================================================================
// 架构分叉：只编 64 位实体逻辑
//
// 原因：
//   抖音同时存在 64 位与 32 位进程。LSPosed 通过 assets/native_init 加载本 so 时，
//   会按目标进程 abi 去 lib/<abi>/ 下找 libdycapture.so。如果 32 位目录缺失，
//   整个模块在 32 位进程会被判定为加载失败。
//
//   simple_hook.h 是 AArch64 专用 inline hook（B / LDR / BL 硬编码编码），
//   无法在 armeabi-v7a 下编译出有效实现。因此 32 位版本编成空壳：
//   存在、可被 dlopen、JNI_OnLoad 正常返回，但不安装任何 hook。
//
//   抖音的四层证书校验链（libttboringssl / libttmverify / CustomVerify / 
//   AndroidCertVerifyResult）实际都在 64 位主进程里执行，32 位空壳不影响功能。
// ============================================================================
#if !defined(__aarch64__)
extern "C" JNIEXPORT jint JNI_OnLoad(JavaVM *vm, void *reserved) {
    __android_log_print(ANDROID_LOG_INFO, "dy-capture-ssl",
                        "32-bit stub loaded (no-op by design, abi=%s)",
                        (sizeof(void *) == 8 ? "64" : "32"));
    return JNI_VERSION_1_6;
}
extern "C" jint JNI_OnLoad_stub_marker() { return 0; }
#else  // ---------------- 以下为 arm64-v8a 实体实现 ----------------

#include "simple_hook.h"
#include "xposed_native_api.h"

#define LOG_TAG "dy-capture-ssl"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {

// ==================== 层1：BoringSSL verify 接管 ====================

using VerifyCb          = int (*)(void *ssl, uint8_t *out_alert);
using SetVerifyFn       = void (*)(void *obj, int mode, VerifyCb cb);
using GetVerifyResultFn = long (*)(void *ssl);

constexpr uintptr_t kSslCtxOff = 0x68;   // SSL_get_SSL_CTX: ldr x0,[x0,#0x68]

SetVerifyFn       g_orig_ssl_set            = nullptr;
GetVerifyResultFn g_orig_get_verify_result  = nullptr;

constexpr int kSslVerifyOk    = 0;
constexpr int kSslVerifyRetry = 2;

std::mutex g_mtx;
std::unordered_map<void *, VerifyCb> g_ssl_cb;   // SSL* -> 该 SSL 自己的原 cb

inline void *SslToCtx(void *ssl) {
    if (!ssl) return nullptr;
    return *reinterpret_cast<void *const *>(
               reinterpret_cast<const char *>(ssl) + kSslCtxOff);
}

// SSL_set_custom_verify 的替换：记下原 cb，再把 MyVerifyCb 写进去
int MyVerifyCb(void *ssl, uint8_t *out_alert);

void SslSetVerifyDetour(void *ssl, int mode, VerifyCb cb) {
    if (cb && cb != MyVerifyCb && ssl) {
        std::lock_guard<std::mutex> lk(g_mtx);
        g_ssl_cb[ssl] = cb;
    }
    if (g_orig_ssl_set) g_orig_ssl_set(ssl, mode, MyVerifyCb);
}

int MyVerifyCb(void *ssl, uint8_t *out_alert) {
    VerifyCb orig = nullptr;
    {
        std::lock_guard<std::mutex> lk(g_mtx);
        if (ssl) {
            auto it = g_ssl_cb.find(ssl);
            if (it != g_ssl_cb.end()) orig = it->second;
        }
    }

    int r = orig ? orig(ssl, out_alert) : kSslVerifyOk;

    static std::atomic<int> n{0};
    int i = n.fetch_add(1, std::memory_order_relaxed);
    if (i < 8 || r == kSslVerifyRetry || !orig || i % 200 == 0) {
        LOGI("verify #%d %s origret=%d -> %d", i, orig ? "ssl" : "MISS", r,
             (r == kSslVerifyRetry) ? kSslVerifyRetry : kSslVerifyOk);
    }
    // 同步失败(1) → ok(0)；异步 retry(2) 原样返回
    return (r == kSslVerifyRetry) ? kSslVerifyRetry : kSslVerifyOk;
}

long GetVerifyResultDetour(void *ssl) {
    long r = g_orig_get_verify_result ? g_orig_get_verify_result(ssl) : 0;
    static std::atomic<int> n{0};
    int i = n.fetch_add(1, std::memory_order_relaxed);
    if (r != 0 || i < 5 || i % 200 == 0) {
        LOGI("SSL_get_verify_result #%d orig=%ld -> 0", i, r);
    }
    return 0;
}

// ==================== 层2：libttmverify.so ====================

// 实测签名：int vcn_custom_verify_2(void* ssl, const char* host, int port)
using VcnVerifyFn = int (*)(void *ssl, const char *host, int port);
VcnVerifyFn g_orig_vcn = nullptr;

int MyVcnVerify(void *ssl, const char *host, int port) {
    int r = g_orig_vcn ? g_orig_vcn(ssl, host, port) : 0;
    static std::atomic<int> n{0};
    int i = n.fetch_add(1, std::memory_order_relaxed);
    if (r != 0 || i < 8 || i % 200 == 0) {
        LOGI("vcn_custom_verify_2 #%d host=%s port=%d orig=%d -> 0",
             i, host ? host : "?", port, r);
    }
    return 0;
}

// ==================== 风控伪装 ====================

using PropGetFn = int (*)(const char *name, char *value);
PropGetFn g_orig_prop_get = nullptr;

int MyPropGet(const char *name, char *value) {
    if (name) {
        if (strstr(name, "proxy") || strstr(name, "vpn") ||
            strstr(name, "debuggable") || strstr(name, "adb") ||
            strstr(name, "ro.secure")) {
            if (value) value[0] = '\0';
            return 0;
        }
    }
    return g_orig_prop_get ? g_orig_prop_get(name, value) : 0;
}

using PtraceFn = long (*)(int req, ...);
PtraceFn g_orig_ptrace = nullptr;

long MyPtrace(int req, ...) {
    (void)req;
    return 0;   // 一律假装成功
}

// ==================== 装配 ====================

// 带最小函数体检查的 hook 安装
bool HookSym(const char *lib, const char *sym, void *detour, void **orig,
             size_t bodySize) {
    void *h = dlopen(lib, RTLD_NOW | RTLD_NOLOAD);
    if (!h) h = dlopen(lib, RTLD_NOW);
    if (!h) return false;

    void *fn = dlsym(h, sym);
    if (!fn) return false;

    if (bodySize < 16) {
        LOGW("%s!%s body=%zu < 16, skip inline hook", lib, sym, bodySize);
        return false;
    }

    bool ok = simplehook::Install(fn, detour, orig, bodySize);
    if (ok) LOGI("hooked %s!%s @%p", lib, sym, fn);
    else    LOGE("hook fail %s!%s @%p", lib, sym, fn);
    return ok;
}

bool TryHookBoringssl() {
    static bool done = false;
    if (done) return true;

    bool a = false, b = false;

    // SSL_set_custom_verify: 16 字节，刚好够
    a = HookSym("libttboringssl.so", "SSL_set_custom_verify",
                (void *)SslSetVerifyDetour, (void **)&g_orig_ssl_set, 16);

    // SSL_get_verify_result: 36 字节，前 4 条含 1 个 BL，可重定位
    b = HookSym("libttboringssl.so", "SSL_get_verify_result",
                (void *)GetVerifyResultDetour, (void **)&g_orig_get_verify_result, 36);

    // SSL_CTX_set_custom_verify 只有 12 字节 → 主动跳过（详见文件头注释）
    LOGI("SSL_CTX_set_custom_verify body=12 <16, skipped by design");

    done = (a || b);
    return done;
}

bool TryHookTtmVerify() {
    static bool done = false;
    if (done) return true;
    done = HookSym("libttmverify.so", "vcn_custom_verify_2",
                   (void *)MyVcnVerify, (void **)&g_orig_vcn, 732);
    return done;
}

bool TryHookProps() {
    static bool done = false;
    if (done) return true;

    void *h = dlopen("libc.so", RTLD_NOW);
    if (!h) return false;

    void *fn = dlsym(h, "__system_property_get");
    if (fn && simplehook::Install(fn, (void *)MyPropGet,
                                  (void **)&g_orig_prop_get, 64)) {
        LOGI("hooked __system_property_get @%p", fn);
        done = true;
    }

    void *pt = dlsym(h, "ptrace");
    if (pt) simplehook::Install(pt, (void *)MyPtrace, (void **)&g_orig_ptrace, 32);

    return done;
}

// 轮询策略：
//   目标 so 由抖音动态加载，必须重试等待。但结构性失败（指令编码不支持、
//   目标已被其他 hook 框架占用）重试再多次也不会变，必须及时止损：
//   否则单进程会刷出上千条同样日志，反而把真正有用的信息挤爆缓冲区。
void *PollThread(void *) {
    bool s1 = false, s2 = false, s3 = false;
    int  hard_fail = 0;          // 连续“原因不变”的失败轮次
    const int kHardFailLimit = 20;  // 2 秒无进展即放弃该目标

    for (int i = 0; i < 1200; ++i) {   // 最长 120 秒
        bool p1 = s1, p2 = s2, p3 = s3;
        if (!s1) s1 = TryHookBoringssl();
        if (!s2) s2 = TryHookTtmVerify();
        if (!s3) s3 = TryHookProps();

        if (s1 && s2 && s3) {
            LOGI("ALL NATIVE HOOKS READY (ssl=%d ttm=%d prop=%d)", s1, s2, s3);
            return nullptr;
        }

        // 只有本轮有任何一个目标从“失败”变“成功”才继续高频轮询
        bool progressed = (s1 != p1) || (s2 != p2) || (s3 != p3);
        if (progressed) {
            hard_fail = 0;
        } else {
            if (++hard_fail >= kHardFailLimit) {
                LOGW("poll give up after %d stalled rounds: ssl=%d ttm=%d prop=%d"
                     " (further retry is pointless, reason is structural)",
                     hard_fail, s1, s2, s3);
                return nullptr;
            }
        }

        // 前期密集等待（so 通常 3~10 秒内加载完），后期降频，减少无效唤醒
        usleep(i < 100 ? 100 * 1000 : 500 * 1000);
    }
    LOGW("poll timeout: ssl=%d ttm=%d prop=%d", s1, s2, s3);
    return nullptr;
}

std::once_flag g_once;

void StartInitAsync() {
    std::call_once(g_once, [] {
        LOGI("init worker start");
        pthread_t t;
        if (pthread_create(&t, nullptr, PollThread, nullptr) == 0) {
            pthread_detach(t);
        } else {
            LOGW("pthread_create failed");
        }
    });
}

}  // namespace

extern "C" [[gnu::visibility("default")]] [[gnu::used]]
jint JNI_OnLoad(JavaVM *, void *) {
    LOGI("JNI_OnLoad");
    StartInitAsync();
    return JNI_VERSION_1_6;
}

extern "C" [[gnu::visibility("default")]] [[gnu::used]]
NativeOnModuleLoaded native_init(const NativeAPIEntries *) {
    LOGI("native_init");
    StartInitAsync();
    return nullptr;
}

#endif  // __aarch64__ —— 32 位空壳分支到此结束