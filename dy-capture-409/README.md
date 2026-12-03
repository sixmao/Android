# dy-capture / 抖音 40.9.0 抓包解钉

LSPosed 模块，**纯动态 hook，不修改抖音 APK、不卸载不重装**。

## 四层校验结构（40.9.0 dex + SO 双重实测）

```
层1  libttboringssl.so
     SSL_CTX_set_custom_verify  @0x49dac (size 12, 无 paciasp)
     SSL_set_custom_verify      @0x49db8 (size 12)
     SSL_get_verify_result      @0x50834 (size 36)
     SSL_get_SSL_CTX            @0x4a638 (ldr x0,[x0,0x68]; ret)  已导出

层2  libttmverify.so
     vcn_custom_verify_2        @0x1474 (732B, 无 paciasp)
     cronet 标准校验链：
       Cronet_CertVerify_Create
       → VerifyParamsV2_Create / host_set / port_set
       → SSL_get0_peer_certificates → sk_num → certs_add
       → SSL_get0_ocsp_response    → 逐字节 ocsp_add
       → SSL_get0_signed_cert_timestamp_list → 逐字节 sct_list_add
       → Cronet_CertVerify_DoVerifyV2
       → VerifyResult_is_issued_by_known_root_get
       返回 (DoVerifyV2_ret > 1) ? 1 : 0
     失败分支：0x16d4 / 0x16fc / 0x170c 三处 mov w20, 1

层3  libttmverifylite.so + Java doVerify
     vcn_internal_custom_verify_android @0x4380 (1444B)
     → JNI CallStaticObjectMethod → doVerify  (反射桥接，30 条指令)
     1) com.ss.ttffmpeg.CustomVerify.doVerify
     2) com.ss.mediakit.vcnlib.CustomVerify.doVerify
     3) com.ss.bduploader.BDAbstractUpload.doVerify
     签名均: ([[BLjava/lang/String;Ljava/lang/String;)I

层4  *AndroidCertVerifyResult（真正的最终出口）
     X509Util.verifyServerCertificates 共 6 处实现：
       com.ttnet.org.chromium.net.X509Util                    (主 cronet)
       com.ttnet.org.chromium.net.AndroidNetworkLibrary
       com.ss.mediakit.vcnlib.X509Util                        (vcn/火山CDN)
       com.ss.videoarch.live.ttquic.X509Util                  (直播 QUIC)
       com.ss.videoarch.live.ttquic.AndroidNetworkLibrary
       com.ss.bduploader.util.X509Util                        (上传)
     全部返回 4 个 AndroidCertVerifyResult：
       com.ttnet.org.chromium.net.AndroidCertVerifyResult
       com.ss.mediakit.vcnlib.AndroidCertVerifyResult
       com.ss.videoarch.live.ttquic.AndroidCertVerifyResult
       com.ss.bduploader.util.AndroidCertVerifyResult
     判定只读两个纯 getter（各 2 条指令）：
       getStatus()I            → 0 (CERT_STATUS_OK)
       isIssuedByKnownRoot()Z  → true
```

**任何一层返回失败，`libmetasec_ml.so` 就把连接标记为风险，cronet 主动 RST，
用户侧表现就是"转圈、无网络、加载失败"。这就是 38 版方案在 40.9.0 断流的完整原因。**

## 四层处理对照

| 层 | 目标 | 处理位置 | 方式 |
|---|---|---|---|
| 层1 | `libttboringssl.so` `SSL_CTX_set_custom_verify @0x49dac`<br>`SSL_set_custom_verify @0x49db8`<br>`SSL_get_verify_result @0x50834` | `dy_capture_ssl.cpp` | Dobby hook；per-CTX + per-SSL 双 map 保存原 callback；同步失败 1→0，异步 retry 2 原样返回 |
| 层2 | `libttmverify.so` `vcn_custom_verify_2 @0x1474` | `dy_capture_ssl.cpp` | Dobby hook，调原函数后恒返回 0 |
| 层3 | Java `doVerify` × 3 类 | `CaptureHookMain.java` | Xposed hook，恒返回 0；类未加载时 500ms × 20 次延迟重试 |
| 层4 | `AndroidCertVerifyResult.getStatus()`<br>`isIssuedByKnownRoot()` × 4 类 | `CaptureHookMain.java` | **最终出口**，`getStatus → 0`、`isIssuedByKnownRoot → true` |

## 风控伪装

| 目标 | 处理 |
|---|---|
| `android.net.Proxy.getDefaultProxy/getHost/getPort` | → null / -1 |
| `System.getProperty(proxy/vpn/socks)` | → null |
| `Runtime.load0` | 过滤 `npth_`、`undead_native_ability`、`libsafemode`、`bytemonitor` |
| `Debug.isDebuggerConnected` | → false |
| `/proc/self/status` 读取 | 阻断（TracerPid 检测） |
| `__system_property_get`（native） | 过滤 proxy / vpn / debuggable / adb / ro.secure |
| `ptrace`（native） | → 0 |

## 关键约束（务必遵守）

1. **不要 hook `libsscronet` 的 `CertVerifyProc`**：`paciasp` 开头的 C++ 虚函数，A15 PAC+TBI 机上 inline hook 必崩。
2. **per-CTX 配对**：cronet 与 odl(PCDN) 用各自不同的 custom_verify cb，全局单 cb 会喂错对象 → SIGSEGV。
3. **必须调原 callback**：boringssl 检测状态不一致会主动 `brk` SIGTRAP。
4. **`retry(2)` 原样返回**：异步校验不能提前放行，否则握手推进但状态没备好。
5. **用 Dobby 不用 ShadowHook**：40.9.0 自带 `libshadowhook.so`（102,328 B），会抢占冲突。
6. **`kSslCtxOff = 0x68` 未变**：`SSL_get_SSL_CTX @0x4a638` 实证 `ldr x0,[x0,#0x68]; ret`。代码里优先 `dlsym("SSL_get_SSL_CTX")`，偏移只作回退。
7. **`native_init` 返回 nullptr**：不注册 so 加载回调，避免 patch linker 触发 cronet 崩溃。

## 构建

```bash
cd /sdcard/MT2/mcp/ssl-capture-409
./gradlew assembleRelease
# 产物 app/build/outputs/apk/release/app-release.apk
```

依赖：NDK r28、Dobby 2.0（prefab）、Xposed API 82（compileOnly）。
ABI：`arm64-v8a` 为主（抖音 40.9.0 的 `lib/arm64-v8a/` 有 267 个 SO）。

## 使用（不卸载不重装抖音）

1. 安装模块 APK。
2. LSPosed 里启用模块，作用域勾选 **抖音 `com.ss.android.ugc.aweme`**。
3. **强制停止抖音**（设置 → 应用 → 抖音 → 强行停止），再正常打开。**不要卸载、不要重装。**
4. 设备配好代理（Charles / mitmproxy），安装并信任其 CA。
5. 观察日志：

```bash
adb logcat -s dy-capture dy-capture-ssl
```

正常应看到：

```
dy-capture: === dy capture hook start, pkg=com.ss.android.ugc.aweme ===
dy-capture: layer3 hooked: com.ss.ttffmpeg.CustomVerify.doVerify
dy-capture: proxy hooked: Proxy.getDefaultProxy() -> null
dy-capture-ssl: hooked libttboringssl.so!SSL_CTX_set_custom_verify @0x...
dy-capture-ssl: hooked libttboringssl.so!SSL_get_verify_result @0x...
dy-capture-ssl: SSL_get_SSL_CTX = 0x... (fallback offset 0x68)
dy-capture-ssl: hooked libttmverify.so!vcn_custom_verify_2 @0x...
dy-capture-ssl: hooked __system_property_get @0x...
dy-capture-ssl: ALL HOOKS READY (ssl=1 ttm=1 prop=1)
dy-capture: layer3 CustomVerify.doVerify host=... certs=N -> 0
dy-capture-ssl: verify #0 ctx origret=1 -> 0
dy-capture-ssl: vcn_custom_verify_2 #0 host=... orig=1 -> 0
```

关键判定：`verify` 和 `vcn_custom_verify_2` 两行都出现 `origret=1 -> 0` 或 `orig=1 -> 0`，
说明原始校验判定失败但被成功放行，**这就是 40.9.0 抓包不断网的标志**。

## 排查

| 日志 | 含义 | 处理 |
|---|---|---|
| `libttmverify.so not loaded yet` 持续 | 层2 的 so 还没被加载 | 抖音进入主界面后会自动加载，轮询会继续（最长 300 秒） |
| `verify #N MISS` 持续 | `ssl->ctx` 反查失败 | 检查是否 `libsscronet-wrapper.so` 创建了独立 CTX；可考虑加 hook 到 wrapper |
| `layer3 hook fail` | `CustomVerify` 类名或签名变了 | 用 MT 管理器在 dex 里搜 `doVerify` 重新确认签名 |
| 抓到包但仍断流 | 层2/层3 有一层没生效 | 看日志里有没有 `vcn_custom_verify_2 #N orig=... -> 0` |

## 关闭

LSPosed 里取消抖音作用域 → 强制停止抖音 → 重新打开，即恢复正常。