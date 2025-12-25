package com.fintek.mx.durian.base;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import com.fintek.mx.durian.R;

public class BaseTitleActivity extends BaseActivity{
    public ImageView iv_base_back;
    public TextView tv_base_title;
    public LinearLayout ll_base_right_nei;
    public TextView tv_base_right_nei;
    public ImageView iv_base_right_nei;

    public LinearLayout ll_base_right_nei1;
    public TextView tv_base_right_nei1;
    public ImageView iv_base_right_nei1;
    public TextView tv_base_right;
    public ImageView iv_base_right;

    public ImageView iv_base_refresh;

    public TextView tv_base_back;
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    public void initTitle(){
        iv_base_back = findViewById(R.id.iv_base_back);
        tv_base_back = findViewById(R.id.tv_base_back);


        tv_base_title = findViewById(R.id.tv_base_title);
        ll_base_right_nei = findViewById(R.id.ll_base_right_nei);
        tv_base_right_nei = findViewById(R.id.tv_base_right_nei);
        iv_base_right_nei = findViewById(R.id.iv_base_right_nei);
        tv_base_right = findViewById(R.id.tv_base_right);
        iv_base_right = findViewById(R.id.iv_base_right);
        iv_base_refresh = findViewById(R.id.iv_base_refresh);



        ll_base_right_nei1 = findViewById(R.id.ll_base_right_nei1);
        tv_base_right_nei1 = findViewById(R.id.tv_base_right_nei1);
        iv_base_right_nei1 = findViewById(R.id.iv_base_right_nei1);

        iv_base_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }


}
