package com.payment.song.capturedebug;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * 抖音 40.9.0 抓包模块 Xposed 入口（纯动态 hook，不改 APK、不卸载重装）。
 *
 * <p>四层校验对应的处理：
 * <ul>
 *   <li>层1 libttboringssl.so custom_verify  → native libdycapture.so（Dobby）</li>
 *   <li>层2 libttmverify.so   vcn_custom_verify_2 → native libdycapture.so（Dobby）</li>
 *   <li>层3 Java doVerify × 3 类 → 本类 Xposed hook（恒返回 0）</li>
 *   <li>层4 AndroidCertVerifyResult.getStatus / isIssuedByKnownRoot × 4 类 → 最终出口</li>
 * </ul>
 *
 * <p>另含风控伪装：
 * <ul>
 *   <li>android.net.Proxy.getDefaultProxy/getHost/getPort → 伪装为无代理</li>
 *   <li>System.getProperty(proxy/vpn/socks) → null</li>
 *   <li>Runtime.load0 / System.loadLibrary 过滤 npth_*、undead_native_ability</li>
 * </ul>
 */
public class CaptureHookMain implements IXposedHookLoadPackage {

    private static final String AWEME = "com.ss.android.ugc.aweme";
    private static final String SELF = "com.payment.song.capturedebug";
    private static final String STATUS_CLASS = "com.payment.song.capturedebug.ModuleStatus";

    /** 层3 的 Java 回调类与方法 —— dex 实测共 3 处，签名完全一致 */
    // 签名：([[BLjava/lang/String;Ljava/lang/String;)I
    //   byte[][] certs, String host, String arg3 -> int
    private static final String[] CLS_CUSTOM_VERIFY = {
            "com.ss.ttffmpeg.CustomVerify",        // native 字符串直接指向（libttmverifylite.so）
            "com.ss.mediakit.vcnlib.CustomVerify", // vcnlib：火山 CDN 链路
            "com.ss.bduploader.BDAbstractUpload",  // 上传链路
    };
    private static final String MTH_DO_VERIFY = "doVerify";

    /** 层4：所有 verifyServerCertificates 的共同出口 —— AndroidCertVerifyResult 纯 getter */
    private static final String[] CLS_VERIFY_RESULT = {
            "com.ttnet.org.chromium.net.AndroidCertVerifyResult",       // cronet 主链路
            "com.ss.mediakit.vcnlib.AndroidCertVerifyResult",           // vcnlib
            "com.ss.videoarch.live.ttquic.AndroidCertVerifyResult",     // 直播 QUIC
            "com.ss.bduploader.util.AndroidCertVerifyResult",           // 上传
    };
    private static final String MTH_GET_STATUS = "getStatus";
    private static final String MTH_IS_KNOWN_ROOT = "isIssuedByKnownRoot";

    /** 风控：VPN 检测 + 测试根证书注入 */
    private static final String[] CLS_NET_LIB = {
            "com.ttnet.org.chromium.net.AndroidNetworkLibrary",
            "com.ss.videoarch.live.ttquic.AndroidNetworkLibrary",
    };
    private static final String MTH_CHECK_VPN = "checkIsVpnOn";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        // 入口哨兵：只要 LSPosed 调用到这里，logcat 必有输出。
        // 之前 dycapture=0 且零日志，就是因为从未进到这里，无法区分
        // "LSPosed 没注入" 与 "注入了但入口抛异常"，先打这一行把两者分开。
        CaptureLog.i("ENTER handleLoadPackage pkg=" + lpparam.packageName
                + " proc=" + lpparam.processName
                + " sdk=" + android.os.Build.VERSION.SDK_INT
                + " abi=" + (android.os.Process.is64Bit() ? "64" : "32"));

        // 模块自身进程：self-hook 作为"已激活"标志
        if (SELF.equals(lpparam.packageName)) {
            XposedHelpers.findAndHookMethod(
                    STATUS_CLASS, lpparam.classLoader,
                    "isModuleActive", XC_MethodReplacement.returnConstant(true));
            return;
        }
        if (!AWEME.equals(lpparam.packageName)) return;

        CaptureLog.i("=== dy capture hook start, pkg=" + lpparam.packageName + " ===");

        hookLayer3(lpparam);
        hookLayer4(lpparam);
        hookVpnCheck(lpparam);
        hookProxy(lpparam);
        hookAntiDebug(lpparam);

        // 加载 native：层1 + 层2 + 风控（属性/ptrace）
        try {
            System.loadLibrary("dycapture");
            CaptureLog.i("libdycapture loaded (layer1+layer2 native hooks)");
        } catch (Throwable t) {
            CaptureLog.e("loadLibrary dycapture failed: " + t);
        }
        CaptureLog.i(ModuleStatus.PROMO);
    }

    // ==================== 层3：Java 自定义证书校验 ====================

    private void hookLayer3(XC_LoadPackage.LoadPackageParam lp) {
        // 签名实测：([[BLjava/lang/String;Ljava/lang/String;)I
        //   byte[][] certs, String host, String arg3 -> int
        // dex 里 3 个类同名同签名，全部 hook（漏一个就会在对应链路断流）
        // 注意：vcnlib / bduploader 可能晚于 handleLoadPackage 才加载，用延迟重试兜住
        for (final String cls : CLS_CUSTOM_VERIFY) {
            hookOneVerifyClass(lp, cls, 0);
        }
    }

    /** 逐个 hook；类未加载时延迟重试（最多 20 次 × 500ms = 10s） */
    private void hookOneVerifyClass(XC_LoadPackage.LoadPackageParam lp,
                                   final String cls, final int attempt) {
        Class<?> clazz = null;
        try {
            clazz = XposedHelpers.findClass(cls, lp.classLoader);
            try {
                Class.forName(cls, false, lp.classLoader);
            } catch (Throwable ignored) {
                // 类存在但尚未初始化，findClass 已足够
            }
        } catch (Throwable t) {
            if (attempt == 0) {
                CaptureLog.w("layer3 class not ready: " + cls + " (will retry)");
            }
        }

        if (clazz == null) {
            if (attempt < 20) {
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                hookOneVerifyClass(lp, cls, attempt + 1);
                            }
                        }, 500);
            } else {
                CaptureLog.e("layer3 class never loaded, give up: " + cls);
            }
            return;
        }

        // 先按精确签名 hook
        try {
            XposedHelpers.findAndHookMethod(
                    clazz, MTH_DO_VERIFY,
                    byte[][].class, String.class, String.class,
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            String host = param.args.length > 1 ? (String) param.args[1] : "?";
                            String arg3 = param.args.length > 2 ? (String) param.args[2] : "?";
                            byte[][] certs = (byte[][]) param.args[0];
                            CaptureLog.i("layer3 " + cls + ".doVerify host=" + host
                                    + " arg3=" + arg3
                                    + " certs=" + (certs == null ? 0 : certs.length)
                                    + " -> 0");
                            return 0;   // 0 = 校验通过
                        }
                    });
            CaptureLog.i("layer3 hooked: " + cls + "." + MTH_DO_VERIFY);
        } catch (Throwable t) {
            CaptureLog.e("layer3 hook fail [" + cls + "]: " + t);
            // 兜底：按方法名暴力匹配所有同名方法（含不同签名）
            try {
                for (java.lang.reflect.Method m : clazz.getDeclaredMethods()) {
                    if (!MTH_DO_VERIFY.equals(m.getName())) continue;
                    XposedBridge.hookMethod(m, XC_MethodReplacement.returnConstant(0));
                    CaptureLog.i("layer3 hooked (by-name): " + cls + "." + m.getName()
                            + " sig=" + java.util.Arrays.toString(m.getParameterTypes()));
                }
            } catch (Throwable t2) {
                CaptureLog.e("layer3 hook fail (by-name) [" + cls + "]: " + t2);
            }
        }
    }

    // ==================== 层4：AndroidCertVerifyResult 共同出口 ====================

    /**
     * 6 个 X509Util.verifyServerCertificates 全部返回 *AndroidCertVerifyResult，
     * 上层 cronet 的判定只读两个纯 getter：
     *   getStatus()            // 2 条指令，CERT_STATUS_OK = 0
     *   isIssuedByKnownRoot()  // 2 条指令
     * 这是所有链路的最终出口，比逐个拦 verifyServerCertificates 更稳、不漏。
     */
    private void hookLayer4(XC_LoadPackage.LoadPackageParam lp) {
        for (final String cls : CLS_VERIFY_RESULT) {
            hookVerifyResultClass(lp, cls, 0);
        }
    }

    private void hookVerifyResultClass(XC_LoadPackage.LoadPackageParam lp,
                                       final String cls, final int attempt) {
        Class<?> clazz = null;
        try {
            clazz = XposedHelpers.findClass(cls, lp.classLoader);
        } catch (Throwable t) {
            if (attempt == 0) {
                CaptureLog.w("layer4 class not ready: " + cls + " (will retry)");
            }
        }
        if (clazz == null) {
            if (attempt < 20) {
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                hookVerifyResultClass(lp, cls, attempt + 1);
                            }
                        }, 500);
            } else {
                CaptureLog.e("layer4 class never loaded, give up: " + cls);
            }
            return;
        }

        // getStatus() -> 0（CERT_STATUS_OK）
        try {
            XposedHelpers.findAndHookMethod(
                    clazz, MTH_GET_STATUS,
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            CaptureLog.i("layer4 " + cls + ".getStatus() -> 0");
                            return 0;
                        }
                    });
            CaptureLog.i("layer4 hooked: " + cls + ".getStatus -> 0");
        } catch (Throwable t) {
            CaptureLog.e("layer4 getStatus hook fail [" + cls + "]: " + t);
        }

        // isIssuedByKnownRoot() -> true
        try {
            XposedHelpers.findAndHookMethod(
                    clazz, MTH_IS_KNOWN_ROOT,
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            return true;
                        }
                    });
            CaptureLog.i("layer4 hooked: " + cls + ".isIssuedByKnownRoot -> true");
        } catch (Throwable t) {
            CaptureLog.e("layer4 isIssuedByKnownRoot hook fail [" + cls + "]: " + t);
        }
    }

    // ==================== 风控：VPN 检测 ====================

    /**
     * AndroidNetworkLibrary.checkIsVpnOn()Z —— 抖音用它判断是否处于 VPN/代理环境。
     * 返回 true 时上层会走风控分支（表现为断流/无网络），这里恒返回 false。
     */
    private void hookVpnCheck(XC_LoadPackage.LoadPackageParam lp) {
        for (final String cls : CLS_NET_LIB) {
            try {
                XposedHelpers.findClass(cls, lp.classLoader);
            } catch (Throwable t) {
                CaptureLog.w("vpn class not loaded yet: " + cls);
                continue;
            }
            try {
                XposedHelpers.findAndHookMethod(
                        cls, lp.classLoader, MTH_CHECK_VPN,
                        XC_MethodReplacement.returnConstant(false));
                CaptureLog.i("vpn hooked: " + cls + ".checkIsVpnOn -> false");
            } catch (Throwable t) {
                CaptureLog.e("vpn hook fail [" + cls + "]: " + t);
            }

            // addTestRootCertificate：抖音会把用户 CA 摘要注入 KeyStore 做比对
            try {
                XposedHelpers.findAndHookMethod(
                        cls, lp.classLoader, "addTestRootCertificate",
                        byte[].class, new XC_MethodReplacement() {
                            @Override
                            protected Object replaceHookedMethod(MethodHookParam param) {
                                CaptureLog.i("vpn block: " + cls + ".addTestRootCertificate");
                                return null;
                            }
                        });
                CaptureLog.i("vpn hooked: " + cls + ".addTestRootCertificate blocked");
            } catch (Throwable t) {
                // 非所有类都有此方法，忽略
            }
        }
    }

    // ==================== 风控伪装：代理 ====================

    private void hookProxy(XC_LoadPackage.LoadPackageParam lp) {
        try {
            XposedHelpers.findAndHookMethod(
                    "android.net.Proxy", lp.classLoader, "getDefaultProxy",
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            return null;   // 无代理
                        }
                    });
            CaptureLog.i("proxy hooked: Proxy.getDefaultProxy() -> null");
        } catch (Throwable t) {
            CaptureLog.e("Proxy.getDefaultProxy hook fail: " + t);
        }

        try {
            XposedHelpers.findAndHookMethod(
                    "android.net.Proxy", lp.classLoader, "getDefaultProxy",
                    String.class, int.class,
                    new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            return null;
                        }
                    });
            CaptureLog.i("proxy hooked: Proxy.getDefaultProxy(String,int) -> null");
        } catch (Throwable t) {
            CaptureLog.e("Proxy.getDefaultProxy(String,int) hook fail: " + t);
        }

        try {
            XposedHelpers.findAndHookMethod(
                    "android.net.Proxy", lp.classLoader, "getHost",
                    String.class, new XC_MethodReplacement() {
                        @Override
                        protected Object replaceHookedMethod(MethodHookParam param) {
                            return null;
                        }
                    });
            XposedHelpers.findAndHookMethod(
                    "android.net.Proxy", lp.classLoader, "getPort",
                    String.class, XC_MethodReplacement.returnConstant(-1));
            CaptureLog.i("proxy hooked: Proxy.getHost/getPort -> null/-1");
        } catch (Throwable t) {
            CaptureLog.e("Proxy.getHost/getPort hook fail: " + t);
        }

        // System.getProperty 过滤代理/VPN 关键字
        try {
            XposedHelpers.findAndHookMethod(
                    "java.lang.System", lp.classLoader, "getProperty",
                    String.class, new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            String key = (String) param.args[0];
                            if (key == null) return;
                            String k = key.toLowerCase();
                            if (k.contains("proxy") || k.contains("vpn")
                                    || k.contains("socks")) {
                                param.setResult(null);
                            }
                        }
                    });
            CaptureLog.i("proxy hooked: System.getProperty(proxy/vpn/socks) -> null");
        } catch (Throwable t) {
            CaptureLog.e("System.getProperty hook fail: " + t);
        }
    }

    // ==================== 风控伪装：反调试 / 进程保活 ====================

    private void hookAntiDebug(XC_LoadPackage.LoadPackageParam lp) {
        // System.loadLibrary 过滤 npth_* / undead_native_ability
        try {
            XposedHelpers.findAndHookMethod(
                    "java.lang.Runtime", lp.classLoader, "load0",
                    Class.class, String.class, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            String path = (String) param.args[1];
                            if (path == null) return;
                            String lower = path.toLowerCase();
                            if (lower.contains("npth_")
                                    || lower.contains("undead_native_ability")
                                    || lower.contains("libsafemode")
                                    || lower.contains("bytemonitor")) {
                                CaptureLog.i("block so load: " + path);
                                param.setResult(null);
                            }
                        }
                    });
            CaptureLog.i("antiDebug hooked: Runtime.load0 filter");
        } catch (Throwable t) {
            CaptureLog.e("Runtime.load0 hook fail: " + t);
        }

        // 关闭调试检测常见入口
        try {
            XposedHelpers.findAndHookMethod(
                    "android.os.Debug", lp.classLoader, "isDebuggerConnected",
                    XC_MethodReplacement.returnConstant(false));
            CaptureLog.i("antiDebug hooked: Debug.isDebuggerConnected -> false");
        } catch (Throwable t) {
            CaptureLog.e("Debug.isDebuggerConnected hook fail: " + t);
        }

        // TracerPid 读取（部分自研检测直接读 /proc/self/status）
        try {
            Class<?> fileInput = XposedHelpers.findClass(
                    "java.io.FileInputStream", lp.classLoader);
            XposedBridge.hookAllConstructors(fileInput, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Object a0 = param.args.length > 0 ? param.args[0] : null;
                    if (a0 instanceof java.io.File) {
                        String p = ((java.io.File) a0).getPath();
                        if (p != null && p.contains("/proc/self/status")) {
                            CaptureLog.i("block /proc/self/status read");
                            param.setResult(null);
                        }
                    } else if (a0 instanceof String) {
                        String p = (String) a0;
                        if (p.contains("/proc/self/status")) {
                            CaptureLog.i("block /proc/self/status read");
                            param.setResult(null);
                        }
                    }
                }
            });
            CaptureLog.i("antiDebug hooked: /proc/self/status read blocked");
        } catch (Throwable t) {
            CaptureLog.e("FileInputStream hook fail: " + t);
        }
    }
}