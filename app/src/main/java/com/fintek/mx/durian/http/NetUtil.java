package com.fintek.mx.durian.http;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;


import com.fintek.mx.durian.base.MyApp;
import com.fintek.mx.durian.customview.ToastUtil;

import org.json.JSONException;
import org.json.JSONObject;


public class NetUtil {
    public static boolean isConnected(Context context) {
        NetworkInfo info = getActiveNetworkInfo(context);
        return info != null && info.isConnected();
    }
    /**
     * 获取活动网络信息
     *
     * @param context 上下文
     * @return NetworkInfo
     */
    private static NetworkInfo getActiveNetworkInfo(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo();
    }

    public static  void showParamError() {
        ToastUtil.showText("添加json参数异常");
    }

    public static void addBaseParam(JSONObject root) throws JSONException {
        root.put("terminal", "iPhone iOS 13.2.3");
        root.put("address", "H5");
        root.put("deviceInfo", "ssss");
//        if(Content.isLogin()){
//            root.put("memberId", Content.getMEMBERID());
//            root.put("balance", Content.getBALANCE());
//            root.put("name", Content.getNAME());
//            root.put("phone", Content.getPHONE());
//            root.put("agency", Content.getAGENCY());
//            root.put("headPic", Content.getHEADPIC());
//            root.put("levelId", Content.getLEVELID());
//            root.put("levelsId", Content.getLEVELSID());
//            root.put("levelsId", Content.getLEVELSID());
//            root.put("token", Content.getToken());
//        }
    }
}
