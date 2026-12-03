// LSPosed Native Hook API（精简头文件）
// 与 LSPosed 官方 native hook API 结构一致，native_init 返回 nullptr
// 表示不注册 so 加载回调，避免 patch linker 触发 cronet 崩溃（38 版实机踩过）

#pragma once

#include <jni.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct NativeAPIEntries {
    uint32_t version;
    void *(*hookFunc)(void *func, void *replace, void **backup);
    void *(*unhookFunc)(void *func);
} NativeAPIEntries;

typedef void *(*NativeOnModuleLoaded)(const NativeAPIEntries *entries);

#ifdef __cplusplus
}
#endif