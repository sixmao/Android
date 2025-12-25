package com.fintek.mx.durian.base;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.trello.rxlifecycle2.components.support.RxFragment;

public abstract class BaseDialogFragment extends DialogFragment  {
    protected Activity mActivity;
    boolean isfirstinto=true;


    /**
     * 获得全局的，防止使用getActivity()为空
     * @param context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.mActivity = (Activity)context;

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container
            , Bundle savedInstanceState) {

        View view = LayoutInflater.from(mActivity)
                .inflate(getLayoutId(), container, false);
        initView(view, savedInstanceState);

        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        System.out.println("-->me---onActivityCreated----");

        initData();
    }

    @Override
    public void onStart() {
        super.onStart();
        System.out.println("-->me---onstart----");
        if(isVisible()) {
            System.out.println("-->me---onstart--isVisible--");
            initMastData();
        }
        isfirstinto=false;
    }



    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        //打开每次切换都会重新请求网络
        System.out.println("-->me---onHiddenChanged----"+hidden);
        if(!hidden&&!isfirstinto){
            initMastData();
        }
    }

    protected  void initMastData(){

    }


    /**
     * 该抽象方法就是 onCreateView中需要的layoutID
     * @return
     */
    protected abstract int getLayoutId();

    /**
     * 该抽象方法就是 初始化view
     * @param view
     * @param savedInstanceState
     */
    protected abstract void initView(View view, Bundle savedInstanceState);


    /**
     * 执行数据的加载
     */
    protected abstract void initData();
}
