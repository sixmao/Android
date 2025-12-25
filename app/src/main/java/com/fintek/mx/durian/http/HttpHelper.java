package com.fintek.mx.durian.http;
import com.fintek.mx.durian.base.MyApp;
import com.fintek.mx.durian.http.OkhttpCacheInterceptor.CacheInterceptor;
import java.io.File;
import java.util.concurrent.TimeUnit;
import okhttp3.Cache;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class HttpHelper {
    public static final String BASE_URL = Content.BASEURL;
    public static final int CONNECT_TIME_OUT = 20000;//毫秒
    private Retrofit mRetrofit;

    private HttpHelper() {
        createRetrofit();
    }


    private void createRetrofit() {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
//                .connectTimeout(CONNECT_TIME_OUT, TimeUnit.MILLISECONDS)
                .readTimeout(10L, TimeUnit.SECONDS)
                .writeTimeout(10L, TimeUnit.SECONDS)
                .connectTimeout(10L, TimeUnit.SECONDS)
                .sslSocketFactory(SSLSocketClient.createSSLSocketFactory())
                .hostnameVerifier(SSLSocketClient.getHostnameVerifier())
                .addInterceptor(new HeaderInterceptor())
                .addInterceptor(new CacheInterceptor(MyApp.getContext()))//添加缓存拦截器，添加缓存的支持
//                .addNetworkInterceptor(new CommonNoNetCache())
//                .addInterceptor(new CommonNoNetCache())
                .cache(new Cache(new File(MyApp.getInstance().getCacheDir(), "http_cache"),
                        1024 * 1024 * 100))//100M的缓存
                .addInterceptor(new CommonLog())
//                .addInterceptor(new ResponseDecryptInterceptor())
//                .addInterceptor(new RequestEncryptInterceptor())
                .build();
        mRetrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)//设置BaseUrl
                .client(okHttpClient)//设置请求的client
                .addConverterFactory(GsonConverterFactory.create())//设置转换器
                .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
                .build();
    }

    private static HttpHelper retrofitManager = null;

    public static HttpHelper getInstance() {
        retrofitManager=new HttpHelper();
        return retrofitManager;
    }

    public Retrofit getRetrofit() {
        return mRetrofit;
    }

}
