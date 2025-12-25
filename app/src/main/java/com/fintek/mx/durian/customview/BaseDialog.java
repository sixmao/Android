package com.fintek.mx.durian.customview;

import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

import androidx.appcompat.app.AlertDialog;



import static android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND;

import com.fintek.mx.durian.R;
import com.fintek.mx.durian.utils.Autil;

public class BaseDialog extends AlertDialog {

    private Context mContext;
    View view;

    public BaseDialog(Context context, View view) {
        super(context, R.style.basedialogstyle);
        this.mContext = context;
        this.view=view;
    }

    public BaseDialog(Context context, boolean cancelable, OnCancelListener cancelListener, View view) {
        super(context, cancelable, cancelListener);
        this.mContext = context;
        this.view=view;
    }

    public BaseDialog(Context context, int themeResId, View view) {
        super(context, themeResId);
        this.mContext = context;
        this.view=view;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        View view = LayoutInflater.from(MyApp.getContext()).inflate(R.layout.sc_exit_dialog, null);
        setContentView(view);
    }

    @Override
    public void show() {
        super.show();
        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        layoutParams.gravity = Gravity.CENTER;
        DisplayMetrics dm = mContext.getResources().getDisplayMetrics();
        int screenheight = dm.heightPixels;
        int screenwidth = dm.widthPixels;
//        layoutParams.height = Autil.dip2px(mContext, 158);
        layoutParams.height = screenheight- Autil.dip2px(mContext, 150);
        layoutParams.width = screenwidth - Autil.dip2px(mContext, 75);
        getWindow().addFlags(FLAG_BLUR_BEHIND);
        getWindow().setAttributes(layoutParams);
    }
}
