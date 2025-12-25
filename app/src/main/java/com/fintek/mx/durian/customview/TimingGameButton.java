package com.fintek.mx.durian.customview;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.CountDownTimer;
import android.util.AttributeSet;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;

import com.fintek.mx.durian.utils.Autil;


public class TimingGameButton extends AppCompatButton {

    private int total, interval,fengdan;
    private TextView textView;
    private TextView tv111;
    private TextView tv222;

    private String psText;
    private RequestCallBack requestCallBack;
    boolean isstart=false;


    public TimingGameButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        // 获取自定义属性，并赋值
        total = 60000;  //记时总时长  单位毫秒
        interval = 1000;  //计时时间间隔，毫秒
//        psText = "continue"; //结束后的文字
        psText = ""; //结束后的文字
        setBackgroundResource(0);
//        setBackgroundResource(R.drawable.selector_yellow_btn); //设置默认样式
    }

    public void setTime(TextView tv111,TextView tv222,TextView tv, int total, int fengdan, int interval){
        this.total=total;
        this.fengdan=fengdan;
        this.interval=interval;
        this.textView=tv;
        this.tv111=tv111;
        this.tv222=tv222;
    }

    public void setOnMyListener(RequestCallBack requestCallBack) {
        this.requestCallBack = requestCallBack;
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

    public class TimeCount extends CountDownTimer {
        private long countDownInterval;

        public TimeCount(long millisInFuture, long countDownInterval) {
            super(millisInFuture, countDownInterval);//参数依次为总时长,和计时的时间间隔
            this.countDownInterval = countDownInterval;
        }

        @Override
        public void onFinish() {//计时完毕时触发
            setText(psText);
            requestCallBack.doFinish();
            setEnabled(true);
        }

        @SuppressLint("SetTextI18n")
        @Override
        public void onTick(long millisUntilFinished) {//计时过程显示
            setEnabled(false);
            long l = (millisUntilFinished) / countDownInterval;
            String s = Autil.formatDateTime(l);
            if(textView!=null) {
                textView.setText(s);
            }
            if(s.contains(":")){
//                s = s.replace(":", "\u00A0\u00A0");
                String[] split = s.split(":");
                tv111.setText(split[0]);
                tv222.setText(split[1]);
            }



//            setText(s);
//            if(l*1000 < total - fengdan||l*1000 == total - fengdan){
//                requestCallBack.doFendan();
//            }
            if(l < 1||l > 55){
                isstart=false;
                requestCallBack.doFendan();
            }else{
                if(!isstart) {
                    requestCallBack.dohuifu(l);
                    isstart=true;
                }
            }
        }
    }


    public interface RequestCallBack {
        void doFendan();
        void doFinish();

        void dohuifu(long l);
    }
}
