package com.fintek.mx.durian.http;

import android.content.Intent;
import android.text.TextUtils;

import com.fintek.mx.durian.base.MyApp;
import com.fintek.mx.durian.utils.SharedPreferencesUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.util.List;

public class Content {

    public static String HUANCUNCONTENT = "huancuncontent";
    public static String BASEURL = "http://18.142.209.7:8101";
//    public static String BASEURL = "https://gateway.pro-xusdt.com";

//    public static String PICURL = "http://179uat.oss-cn-hongkong.aliyuncs.com/";
    public static String PICURL = "http://";


    public static int money7=0;

    public static int beishu=0;

    public static String UID="uid";   //uid
    public static String TOKEN="token";
    public static String IMTOKEN="imtoken";   //imtoken
    public static String GROUPID="groupid";   //groupid


    public static String USERNMAE="username";
    public static String PSD="psd";
    public static String USERINFO="userinfo";
    public static String NICKNAME="nickname";
    public static String GOLDECOIN="goldcoin";   //用户金额
    public static String PHONE="phone";   //手机号码
    public static String SEX="sex";   //性别
    public static String PIC="pic";   //头像
    public static String BIRTHDAY="birthday";   //生日
    public static String EMAIL="email";   //邮箱
    public static String AREACODE="areaCode";   //区号
    public static String USERLEVEL="userLevel";   //vip等级
    public static String PROXYSTATUS="proxyStatus";   //是否为代理
    public static String ISUNRED="isUnreadMsg";   //是否有未读消息
    public static String CREATETIME="createtime";   //是否有未读消息


    public static String NOWLANGUAGE="nowlanguage";


    public static int guangg=0;
    public static int huod=0;
    public static int sixin=0;

    public static boolean ISBDBACK=false;


    public static String tiaozhuanremark="";

    public static String ISZIJINPSD="iszijinpsd";   //是否设置资金密码
    public static String CONFIGBEAN="configbean";   //初始化相关配置
    public static String COUNTRYBEAN="countrybean";   //国际化相关配置



    /**
     * 是否登录
     */
    public static boolean isLogin(){
        return !SharedPreferencesUtil.getString(MyApp.getContext(), TOKEN, "").equals("");
    }

    /**
     * 获取token
     */
    public static String getToken(){
        return SharedPreferencesUtil.getString(MyApp.getContext(), TOKEN, "");
    }

    /**
     * 获取USERNMA
     */
    public static String getUSERNMAE(){
        return SharedPreferencesUtil.getString(MyApp.getContext(), USERNMAE, "");
    }

    /**
     * 获取PSD
     */
    public static String getPSD(){
        return SharedPreferencesUtil.getString(MyApp.getContext(), PSD, "");
    }

    /**
     * 设置PSD
     */
    public static void setPSD(String psd){
        SharedPreferencesUtil.putString(MyApp.getContext(),PSD,psd);
    }





}