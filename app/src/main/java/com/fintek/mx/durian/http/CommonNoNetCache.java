package com.fintek.mx.durian.http;

import android.util.Log;
import androidx.annotation.NonNull;

import com.fintek.mx.durian.base.MyApp;
import com.fintek.mx.durian.utils.Autil;

import java.io.IOException;
import java.nio.charset.Charset;
import okhttp3.CacheControl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;

/**
 * 设置没有网络的情况下，
 *  的缓存时间
 *  通过：addInterceptor 设置
 */
public  class CommonNoNetCache implements Interceptor {
    private String logTag = "-->";
    private int maxCacheTimeSecond = 3600*24*30;

    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        if (!NetUtil.isConnected(MyApp.getInstance())) {
           request = request.newBuilder()
             .cacheControl(CacheControl.FORCE_CACHE).build();
            Log.e(logTag,"intercept:no network ");
        }
        Response response = chain.proceed(request);
        if (NetUtil.isConnected(MyApp.getInstance())) {
            //有网络情况下，超过1分钟，则重新请求，否则直接使用缓存数据get
//            int maxAge = 120; //缓存0分钟
//            String cacheControl = "public,max-age=" + maxAge;
//            //当然如果你想在有网络的情况下都直接走网络，那么只需要
//            //将其超时时间maxAge设为0即可
//            return response.newBuilder()
//                    .removeHeader("Cache-Control")
//                    .removeHeader("Pragma")
//                    .header("Cache-Control",cacheControl).build();
            String url = request.url().toString();
            Log.e("-->", "EnhancedCacheInterceptor -> key:" + url.replaceAll("\\?",""));
            Charset charset = Charset.forName("UTF-8");
            ResponseBody responseBody = response.body();
            MediaType contentType = responseBody.contentType();

            BufferedSource source = responseBody.source();
            source.request(Long.MAX_VALUE);
            Buffer buffer = source.buffer();
            if (contentType != null) {
                charset = contentType.charset(Charset.forName("UTF-8"));
            }

            String json = buffer.clone().readString(charset);
            String key = url.toLowerCase().replaceAll(Content.BASEURL,"").replaceAll(":", "").replaceAll("/", "").replaceAll("\\.", "").replaceAll("\\?", "").replaceAll("=", "").replaceAll("%","");
            CacheUtil.addDiskCache(Autil.convertString(key),json);
//            CacheManager.getInstance().putCache(url, json);
            return response.newBuilder().build();

        } else {
            //无网络时直接取缓存数据，该缓存数据保存1周只适用于get请求
//            int maxStale = 60 * 60 * 24 * 7 * 1;  //1周
//            return response.newBuilder()
//                    .removeHeader("Cache-Control")
//                    .header("Cache-Control", "public,only-if-cached,max-stale=" + maxStale)
//                    .removeHeader("Pragma").build();

            //下面是post
            String url = request.url().toString();
            String key = url.toLowerCase().replaceAll(Content.BASEURL,"").replaceAll(":", "").replaceAll("/", "").replaceAll("\\.", "").replaceAll("\\?", "").replaceAll("=", "").replaceAll("%","");
            String cache= CacheUtil.getDiskCache(Autil.convertString(key));
            Content.HUANCUNCONTENT=cache;
            return response.newBuilder().build();

        }
    }
}
