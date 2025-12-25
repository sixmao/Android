package com.fintek.mx.durian.customview;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.CountDownTimer;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatButton;

import com.fintek.mx.durian.R;


public class TimingButtonLogin extends AppCompatButton {

    private int total, interval;
    private String psText;

    public TimingButtonLogin(Context context, AttributeSet attrs) {
        super(context, attrs);
        // 获取自定义属性，并赋值
        total = 180000;  //记时总时长  单位毫秒
        interval = 1000;  //计时时间间隔，毫秒
//        psText = getResources().getString(R.string.phone_chongixn); //结束后的文字
        psText = "重新获取"; //结束后的文字
        setBackgroundResource(R.drawable.selector_lghtgreen_btn_login); //设置默认样式
    }

    //执行
    TimeCount time;
    public void start() {
        time = new TimeCount(total, interval);
        time.start();
    }
    //执行
    public void stop() {
        if(time!=null){
            time.cancel();
        }
    }
    public void finish() {
        if(time!=null){
            time.cancel();
        }
        setText(psText);
        setEnabled(true);
    }

    public class TimeCount extends CountDownTimer {
        private long countDownInterval;

        public TimeCount(long millisInFuture, long countDownInterval) {
            super(millisInFuture, countDownInterval);//参数依次为总时长,和计时的时间间隔
            this.countDownInterval = countDownInterval;
        }

        @Override
        public void onFinish() {//计时完毕时触发
            setText(psText);
            setEnabled(true);
        }

        @SuppressLint("SetTextI18n")
        @Override
        public void onTick(long millisUntilFinished) {//计时过程显示
            setEnabled(false);
            System.out.println("millisUntilFinished---"+millisUntilFinished);
            setText(millisUntilFinished / countDownInterval + "s");
        }
    }
}
