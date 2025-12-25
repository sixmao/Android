package com.fintek.mx.durian.customview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.fintek.mx.durian.R;


/**
 * 加载提醒对话框
 */
public class GlobalProgressDialog extends AlertDialog {
    TextView tv_jiazai;
    private boolean mCancelable = true;
    private String text = "";
    private int mDialogSize = (int) Resources.getSystem().getDisplayMetrics().density * 100;

    public GlobalProgressDialog(Context context, boolean cancelable) {
        this(context, R.style.GlobalProgressDialog);
        mCancelable = cancelable;
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
    }

    public GlobalProgressDialog(Context context, boolean cancelable,String ss) {
        this(context, R.style.GlobalProgressDialog);
        mCancelable = cancelable;
        text=ss;
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
    }

    public GlobalProgressDialog(Context context, int theme) {
        super(context, theme);
        if (context instanceof Activity) {
            setOwnerActivity((Activity) context);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        init(getContext());
    }

    private void init(Context context) {
        //设置是否可取消
        setCancelable(mCancelable);
        setCanceledOnTouchOutside(mCancelable);

        View inflate = LayoutInflater.from(context).inflate(R.layout.global_progress_loading, null);
        setContentView(inflate);


        Window window = getWindow();
        if (window == null) return;
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = mDialogSize;
        params.height = mDialogSize;
        getWindow().setAttributes(params);

        tv_jiazai = inflate.findViewById(R.id.tv_jiazai);
        if(!text.equals("")){
            tv_jiazai.setText(text);
        }else{
            tv_jiazai.setText("加载中");
        }
    }

}