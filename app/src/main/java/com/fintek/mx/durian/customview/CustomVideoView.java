package com.fintek.mx.durian.customview;

import android.app.Activity;
import android.content.Context;
import android.media.MediaPlayer;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.widget.VideoView;

import com.fintek.mx.durian.utils.Autil;


public class CustomVideoView extends VideoView {

    Activity activity;

    public CustomVideoView(Context context) {
        super(context);
        activity= (Activity) context;

    }

    public CustomVideoView(Context context, AttributeSet attrs) {

        super(context, attrs);
        activity= (Activity) context;

    }

    public CustomVideoView(Context context, AttributeSet attrs, int defStyle) {

        super(context, attrs, defStyle);
        activity= (Activity) context;

    }

    @Override

    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
//我们重新计算高度
//        int width = getDefaultSize(0, widthMeasureSpec);

        int width = Autil.getSreenWidth(activity);

        int height = getDefaultSize(0, heightMeasureSpec);

        setMeasuredDimension(width, height);

    }

    @Override

    public void setOnPreparedListener(MediaPlayer.OnPreparedListener l) {

        super.setOnPreparedListener(l);

    }

    @Override

    public boolean onKeyDown(int keyCode, KeyEvent event) {

        return super.onKeyDown(keyCode, event);

    }

}
