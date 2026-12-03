package com.payment.song.capturedebug;

/** 模块状态与文案。isModuleActive 在模块自身进程会被 self-hook 替换为 true。 */
public final class ModuleStatus {

    public static final String PROMO =
            "dy-capture 40.9.0 | layer1 boringssl custom_verify"
            + " + layer2 vcn_custom_verify_2"
            + " + layer3 CustomVerify.doVerify";

    private ModuleStatus() {}

    /** 未激活时返回 false；模块自身进程内由 Xposed 替换为 true。 */
    public static boolean isModuleActive() {
        return false;
    }
}