package com.fintek.mx.durian.customview;

import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;

import com.fintek.mx.durian.R;
import com.fintek.mx.durian.base.MyApp;
import com.fintek.mx.durian.utils.Autil;

public class BaseNormalDialog1 extends AlertDialog {

    private Context mContext;
    private String title;
    private String des;
    private String ok;

    public BaseNormalDialog1(Context context, String title, String des,String ok) {
        super(context, R.style.basedialogstyle);
        this.mContext = context;
        this.title=title;
        this.des=des;
        this.ok=ok;
    }

    public BaseNormalDialog1(Context context, String title, String des,String ok, boolean cancelable, OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
        this.mContext = context;
        this.title=title;
        this.des=des;
        this.ok=ok;

    }

    public BaseNormalDialog1(Context context, int themeResId, String title, String des,String ok) {
        super(context, themeResId);
        this.mContext = context;
        this.title=title;
        this.des=des;
        this.ok=ok;

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View view = LayoutInflater.from(MyApp.getContext()).inflate(R.layout.basedialog1, null);
        TextView tv_bsedialog_title = view.findViewById(R.id.tv_bsedialog_title1);
        TextView tv_bsedialog_des = view.findViewById(R.id.tv_bsedialog_des1);
        TextView tv_bsedialog_cancel = view.findViewById(R.id.tv_bsedialog_cancel1);
        TextView tv_bsedialog_ok = view.findViewById(R.id.tv_bsedialog_ok1);
        tv_bsedialog_ok.setText(ok);
        tv_bsedialog_title.setText(title);
        tv_bsedialog_des.setText(des);
        tv_bsedialog_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        tv_bsedialog_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener!=null) {
                    listener.OnListener();
                }
            }
        });
        setContentView(view);
//        show();
    }


    @Override
    public void show() {
        super.show();
        System.out.println("-->--点击退出show");

        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        layoutParams.gravity = Gravity.CENTER;
        DisplayMetrics dm = mContext.getResources().getDisplayMetrics();
        int screenheight = dm.heightPixels;
        int screenwidth = dm.widthPixels;
        layoutParams.height = Autil.dip2px(mContext, 158);
//        layoutParams.width = screenwidth - Autil.dip2px(mContext, 75);
//        getWindow().addFlags(FLAG_BLUR_BEHIND);
        getWindow().setAttributes(layoutParams);
    }


    // 定义一个接口
    public interface  onListener{
        void OnListener();
    }
    /**
     *定义一个变量储存数据
     */
    private onListener listener;
    /**
     *提供公共的方法,并且初始化接口类型的数据
     */
    public void setListener( onListener listener){
        this.listener = listener;
    }
}
