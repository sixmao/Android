package com.fintek.mx.durian.ui.home;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.VideoView;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.fintek.mx.durian.R;

public class MainActivity2 extends AppCompatActivity {

    private LottieAnimationView animationView;
    private VideoView videoBackground;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 隐藏ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main2);

        animationView = findViewById(R.id.animationView);
        videoBackground = findViewById(R.id.video_background);

        // 设置视频路径
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.qwe);
        videoBackground.setVideoURI(videoUri);

        // 循环播放视频
        videoBackground.setOnPreparedListener(mediaPlayer -> {
            mediaPlayer.setLooping(true);
            videoBackground.start();
        });

        // 模拟加载数据，3秒后隐藏动画
        new Handler().postDelayed(() -> {
            animationView.setVisibility(View.GONE);
            // 在这里显示实际的内容
            // 你可以在这里添加代码来显示你想要的内容
        }, 30000000); // 3秒
    }
}
