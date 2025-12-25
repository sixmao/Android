package com.fintek.mx.durian.http;

import androidx.annotation.NonNull;


import com.fintek.mx.durian.utils.Autil;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;


public class HeaderInterceptor implements Interceptor {

    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();
        Request.Builder builder = originalRequest.newBuilder();

        String time= Autil.getTimechuo();
        //设置具体的header内容
//        System.out.println("Content.isLogin()---"+ Content.isLogin());
//        builder.header("terminal", "AAA");
//            builder.header("address", "APP");
//        builder.header("deviceInfo","12333");
        builder.header("Content-Type", "application/json");
        builder.header("os", "1");
        builder.header("X-UDID", Autil.getDeviceId());
        builder.header("X-AppVersion", "1");
        builder.header("appId", "xusdt");
        builder.header("P-G", "N");
        builder.header("X-Sign", Autil.getHeadsign(time));
        builder.header("X-Timestamp",time);

        builder.header("Accept-Language","en");

        if(Content.isLogin()) {
            System.out.println("添加请求头了-------------------");
            builder.header("Authorization", "Bearer "+Content.getToken());
            builder.header("X-U","Content.getUID()");

//            builder.header("Content-Type", "application/json");
        }
        Request.Builder requestBuilder =
                builder.method(originalRequest.method(), originalRequest.body());
        Request request = requestBuilder.build();

        return chain.proceed(request);
    }
}
