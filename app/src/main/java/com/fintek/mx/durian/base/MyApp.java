package com.fintek.mx.durian.base;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;

public class MyApp extends Application {
    private static Context context;
    public  static  boolean  cunkuanneedfinish=false;
    public  static  MyApp  app;

    public static String myphone="";

//    public static String bseUrl="http://190.92.216.158:7874/"; // 中文

//    public static String bseUrl="http://190.92.216.158:9982/"; // 中文


    public static String bseUrl="http://huobijys.com/";  // 印尼
    public static String userid="";

    public static int TYPE=0;//0为中文，1为印尼 ,2为新加坡 ，3为马来西亚


    public static String qvhao="";


    public  static  MyApp  getInstance(){
        return  app;
    }
    @Override
    public void onCreate() {
        super.onCreate();

//        MultiDex.install(this);
        app = this;
        context=getApplicationContext();


    }
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }
    public static Context getContext() {
        return context;
    }

}
