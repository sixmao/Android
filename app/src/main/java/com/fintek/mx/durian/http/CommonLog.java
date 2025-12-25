package com.fintek.mx.durian.http;

import android.util.Log;
import androidx.annotation.NonNull;
import java.io.IOException;
import java.nio.charset.Charset;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

/**
 * 设置一个日志打印拦截器
 * 通过：addInterceptor 设置
 */
public class CommonLog implements Interceptor {
    private final Charset UTF8 = Charset.forName("UTF-8");

    //统一的日志输出控制，可以构造方法传入，统一控制日志
    private boolean logOpen = true;
    //log的日志TAG
    private String logTag = "-->";

    public CommonLog() {}

    public CommonLog(boolean logOpen) {
        this.logOpen = logOpen;
    }

    public CommonLog(String logTag) {
        this.logTag = logTag;
    }

    public CommonLog(boolean logOpen, String logTag) {
        this.logOpen = logOpen;
        this.logTag = logTag;
    }

    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {

        Request request = chain.request();
        RequestBody requestBody = request.body();
        long t1 = System.currentTimeMillis();//请求发起的时间
        Response response = chain.proceed(request);
        long t2 = System.currentTimeMillis();//收到响应的时间
        String body = null;
        if(requestBody != null) {
            Buffer buffer = new Buffer();
            requestBody.writeTo(buffer);

            Charset charset = UTF8;
            MediaType contentType = requestBody.contentType();
            if (contentType != null) {
                charset = contentType.charset(UTF8);
            }
            body = buffer.readString(charset);




        }

        Log.e(logTag,"发送请求\n"+
                "method："+ request.method()+"\n" +
                "url："+request.url()+"\n" +
                "headers: "+request.headers()+"\n"+
                "body: "+body);

        if (logOpen) {
            //这里不能直接使用response.body().string()的方式输出日志
            //因为response.body().string()之后，response中的流会被关闭，程序会报错，我们需要创建出一
            //个新的response给应用层处理
            ResponseBody responseBody = response.peekBody(1024 * 1024);
            Log.e(logTag, "响应结果\n"+response.request().url() + " , use-timeMs: " + (t2 - t1) + " , mydata: " + responseBody.string());
        }
        return response;
    }
}
