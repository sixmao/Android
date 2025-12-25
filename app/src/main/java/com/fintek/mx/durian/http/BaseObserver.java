package com.fintek.mx.durian.http;

import android.content.Context;
import android.content.Intent;

import com.fintek.mx.durian.base.MyApp;
import com.fintek.mx.durian.bean.HttpResult;
import com.fintek.mx.durian.customview.GlobalProgressDialog;
import com.fintek.mx.durian.customview.ToastUtil;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.text.ParseException;
import javax.net.ssl.SSLHandshakeException;
import io.reactivex.Observer;
import io.reactivex.disposables.Disposable;
import okhttp3.ResponseBody;
import retrofit2.HttpException;


public abstract class BaseObserver<T> implements Observer<HttpResult<T>> {
    public GlobalProgressDialog mpb;
    Context context;
    public BaseObserver(Context context, boolean cancel) {
        if (context != null) {
            this.context=context;
//            mpb=new GlobalProgressDialog(context,cancel);
        }
    }

    public BaseObserver(Context context, boolean cancel,int aaa) {
        if (context != null) {
            this.context=context;
            if(aaa!=99) {
                mpb = new GlobalProgressDialog(context, cancel);
            }
        }
    }




    public BaseObserver(Context context, boolean cancel,int aaa,String s) {
        if (context != null) {
            this.context=context;
            if(aaa!=99) {
                mpb = new GlobalProgressDialog(context, cancel,s);
            }
        }
    }
    public BaseObserver(Context context) {
        this.context=context;
    }


    @Override
    public void onSubscribe(@NotNull Disposable d) {
        showloading();
    }

    void showloading(){
        if(mpb!=null){
            if(!mpb.isShowing()&&!mpb.getOwnerActivity().isFinishing()){
                mpb.show();
            }
        }
    }
    void hideloading(){
        if(mpb!=null){
            if(mpb.isShowing()&&!mpb.getOwnerActivity().isFinishing()){
                mpb.dismiss();
            }
        }
    }

//    @Override
//    public void onNext(HttpResult<T> value) {
//        System.out.println("-->value.getMsg()"+value.getMsg());
//        if (value instanceof HttpResult) {
//            if (value.getCode() == 0) {
//                System.out.println("value.isEncryptFlag()----"+value.isEncryptFlag());
//                onSuccess(value.getData());
//                onFinish();
//            }
//            else if(value.getCode()==401){
//                //登陆过期，清除缓存和登录信息
//                System.out.println("-->走这里了吗？？？");
////                onFailed(value.getCode(),value.getMsg());
//                Content.clearUserInfo();
//                ToastUtil.showText("登陆过期");
//                jumpLogin();
//            }
//            else{
//                onFailed(value.getCode(),value.getMsg());
//            }
//        }else{
//            onFailed(789,"数据格式错误");
//        }
//    }


    @Override
    public void onNext(HttpResult<T> value) {
        System.out.println("-->value.getMsg()"+value.getMsg());
        if (value instanceof HttpResult) {
            if (value.getCode() == 0) {
                System.out.println("value.isEncryptFlag()----"+value.isEncryptFlag());
                onSuccess(value.getData());
                onFinish();
            }
            else if(value.getCode()==401){
                //登陆过期，清除缓存和登录信息
                System.out.println("-->走这里了吗？？？");
//                onFailed(value.getCode(),value.getMsg());
//                Content.clearUserInfo();
                ToastUtil.showText("登陆过期");
                jumpLogin();
            }
            else{
                onFailed(value.getCode(),value.getMsg());
            }
        }else{
            onFailed(789,"数据格式错误");
        }
    }



    @Override
    public void onError(Throwable e) {
        onFailed(13145,"");
        if (!NetUtil.isConnected(MyApp.getContext())) {
            ToastUtil.showText("当前网络不可用，请检查网络情况");
            onHuancunSuccess(Content.HUANCUNCONTENT);
        } else {
            if (e instanceof JsonParseException
                    || e instanceof JSONException
                    || e instanceof ParseException) {
                //解析错误
                ToastUtil.showText("数据解析错误");
            } else if (e instanceof ConnectException) {
                //网络错误
                ToastUtil.showText("网络错误");
                onHuancunSuccess(Content.HUANCUNCONTENT);
            } else if (e instanceof UnknownHostException || e instanceof SocketTimeoutException) {
                //连接错误
                onHuancunSuccess(Content.HUANCUNCONTENT);
                ToastUtil.showText("连接错误");
            } else if(e instanceof SSLHandshakeException){
                //证书错误
                ToastUtil.showText("证书校验失败");
            } else if(e instanceof HttpException){
                e.printStackTrace();
                ToastUtil.showText("Http错误"+e.toString());
            } else {
                //未知错误
                System.out.println("--"+e.toString());
                ToastUtil.showText("未知错误"+e.toString());
            }
        }
        onFinish();
    }

    private void jumpLogin() {
//        Intent intent = new Intent(MyApp.getContext(), LoginActivity.class);
//        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        MyApp.getContext().startActivity(intent);
    }

    protected void onHuancunSuccess(String cache) {

    }

    @Override
    public void onComplete() {
        System.out.println("onComplete");
        onFinish();
    }

    protected abstract void onSuccess(T t);

    public void onFailed(int error_code, String error_msg){
        onFinish();
        if(error_code!=13145) {
//            ToastUtil.showText(error_code + "-->" + error_msg);
            ToastUtil.showText(error_msg);
        }
    }

    public void onFinish(){
        System.out.println("onFinish");
        hideloading();
    }
}
