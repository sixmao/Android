package com.payment.song.capturedebug;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** 模块界面：显示激活状态与三层 hook 说明。无业务逻辑，仅自检用。 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        ll.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("dy-capture 40.9.0");
        title.setTextSize(20);
        title.setTextColor(Color.BLACK);
        ll.addView(title);

        TextView status = new TextView(this);
        boolean active = ModuleStatus.isModuleActive();
        status.setText(active
                ? "LSPosed 已激活 ✓\n作用域需勾选：抖音 com.ss.android.ugc.aweme"
                : "LSPosed 未激活 ✗\n请在 LSPosed 中启用本模块并勾选抖音");
        status.setTextSize(15);
        status.setTextColor(active ? Color.parseColor("#1B8A2F") : Color.parseColor("#C62828"));
        status.setPadding(0, pad, 0, 0);
        ll.addView(status);

        TextView body = new TextView(this);
        body.setTextSize(13);
        body.setTextColor(Color.DKGRAY);
        body.setPadding(0, pad, 0, 0);
        body.setText(
                "三层校验处理：\n"
                + "  层1  libttboringssl.so\n"
                + "        SSL_CTX_set_custom_verify @0x49dac\n"
                + "        SSL_get_verify_result     @0x50834\n"
                + "        (kSslCtxOff = 0x68)\n"
                + "  层2  libttmverify.so\n"
                + "        vcn_custom_verify_2       @0x1474\n"
                + "  层3  Java\n"
                + "        com.ss.ttffmpeg.CustomVerify.doVerify\n"
                + "        ([[BLjava/lang/String;Ljava/lang/String;)I\n"
                + "\n"
                + "风控伪装：\n"
                + "  android.net.Proxy → null\n"
                + "  System.getProperty(proxy/vpn/socks) → null\n"
                + "  Runtime.load0 过滤 npth_/undead/safemode\n"
                + "  Debug.isDebuggerConnected → false\n"
                + "  /proc/self/status 读取阻断\n"
                + "  __system_property_get 过滤(native)\n"
                + "  ptrace → 0 (native)\n"
                + "\n"
                + "使用步骤：\n"
                + "  1. LSPosed 勾选本模块 + 作用域选抖音\n"
                + "  2. 强制停止抖音再打开（不卸载不重装）\n"
                + "  3. 配好代理(Charles/mitmproxy)并装 CA\n"
                + "  4. 看日志：adb logcat -s dy-capture dy-capture-ssl\n"
                + "\n"
                + "关闭方式：LSPosed 取消抖音作用域，重启抖音");
        ll.addView(body);

        sv.addView(ll);
        setContentView(sv);
    }
}