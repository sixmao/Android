package com.fintek.mx.durian.web;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Environment;
import android.text.Spanned;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.fintek.mx.durian.R;
import com.fintek.mx.durian.utils.SpanUtils;
import com.liulishuo.okdownload.DownloadTask;

import java.io.File;


/**
 * 更新对话框
 */
public class UpdateDialog extends Dialog implements View.OnClickListener {
    TextView tv_nouodate;
    private TextView mTvUpdateVersionName;
    private TextView mTvUpdateMsg;
    private String mDownloadUrl;
    private boolean cancelable;

    public UpdateDialog(Context context, boolean cancelable) {
        super(context, R.style.CustomDialog);
        setContentView(R.layout.dialog_update);
        setCancelable(cancelable);
        setCanceledOnTouchOutside(cancelable);
        this.cancelable = cancelable;
        mTvUpdateVersionName = findViewById(R.id.tv_update_version_name);
        mTvUpdateMsg = findViewById(R.id.tv_update_msg);
        View close = findViewById(R.id.iv_update_close);
        tv_nouodate = findViewById(R.id.tv_nouodate);


        if (!cancelable) close.setVisibility(View.INVISIBLE);
        close.setOnClickListener(this);
        findViewById(R.id.tv_update_immediately).setOnClickListener(this);
        findViewById(R.id.tv_nouodate).setOnClickListener(this);
    }


    public void setQianggen(boolean isQianggeng){
        if(isQianggeng){
            tv_nouodate.setVisibility(View.INVISIBLE);
        }else{
            tv_nouodate.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public void onClick(View v) {
        int i = v.getId();
        if (i == R.id.iv_update_close) {
            dismiss();
        } else if (i == R.id.tv_update_immediately) {
            systemDownload(mDownloadUrl);
            dismiss();
        } else if(i ==R.id.tv_nouodate){
            if (mlistener!=null) {
                mlistener.OnListener();
            }
            dismiss();
        }
    }

    public void setDownloadUrl(String downloadUrl) {
        mDownloadUrl = downloadUrl;
    }

    @SuppressLint("SetTextI18n")
    public void setUpdateVersionName(String versionName) {
        mTvUpdateVersionName.setText("最新版本：" + versionName);
    }

    @SuppressLint("SetTextI18n")
    public void setUpdateMessage(String message) {
        mTvUpdateMsg.setText(message);
//        mTvUpdateMsg.setText(formatText(message));
    }


    private void systemDownload(String url) {
        NumProgressDialog dialog = new NumProgressDialog(getContext(), cancelable, R.style.BaseDialogTheme);
        String fileName = System.currentTimeMillis() + getUrlName(url);
        DownloadTask task = new DownloadTask.Builder(url, getDiskCacheDir(getContext()))
                .setFilename(fileName)
                .setMinIntervalMillisCallbackProcess(30)
                .setPassIfAlreadyCompleted(false)
                .build();
        task.enqueue(new ApkDownLoadListener(getContext(), dialog));
    }

    private File getDiskCacheDir(Context context) {
        if (Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())
                || !Environment.isExternalStorageRemovable()) {
            return context.getExternalCacheDir();
        } else {
            return context.getCacheDir();
        }
    }

    @Override
    public void show() {
        Window window = getWindow();
        if (window != null) {
            WindowManager.LayoutParams attributes = window.getAttributes();
            if (attributes != null) {
                int intrinsicHeight = ContextCompat.getDrawable(getContext(), R.drawable.cclose).getIntrinsicHeight();
                attributes.y = attributes.y - intrinsicHeight / 2;
                window.setAttributes(attributes);
            }
        }
        super.show();

    }

    /**
     * 获取文件名
     */
    private String getUrlName(String url) {
        String[] split = url.split("/");
        return split[split.length - 1];
    }

    private Spanned formatText(String message) {
        if (TextUtils.isEmpty(message)) return null;
        String[] split = message.split(";");
        SpanUtils span = new SpanUtils();
        for (String line : split) {
//            span.appendImage(R.drawable.update_circle, SpanUtils.ALIGN_TOP)
//                .append(line).append("\n");
        }
        return span.create();
    }



    // 定义一个接口
    public interface  onListener{
        void OnListener();
    }
    /**
     *定义一个变量储存数据
     */
    private onListener mlistener;
    /**
     *提供公共的方法,并且初始化接口类型的数据
     */
    public void setListener(onListener listener){
        this.mlistener = listener;
    }
}
