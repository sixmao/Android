package com.fintek.mx.durian.web;

import androidx.annotation.Nullable;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewTreeObserver;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import com.fintek.mx.durian.R;
import com.fintek.mx.durian.base.BaseTitleActivity;
import com.fintek.mx.durian.http.HttpHelper;
import com.fintek.mx.durian.http.RxSchedulers;
import com.fintek.mx.durian.utils.ImageUtil;
import com.fintek.mx.durian.utils.PermissionUtil;
import com.trello.rxlifecycle2.android.ActivityEvent;
import com.hjq.permissions.OnPermissionCallback;
import com.hjq.permissions.Permission;
import com.hjq.permissions.XXPermissions;

import java.io.File;
import java.util.List;

public class KefuActivity extends BaseTitleActivity implements EasonWebChromeClient.OpenFileChooserCallBack {
    RelativeLayout mainRoot;
    WebView webView;
    ProgressBar progressBar;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kefu);

        initTitle();
        tv_base_title.setText("在线客服");

        mainRoot = findViewById(R.id.mainRoot);
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);

        initUI();
        initData();
        webView.setWebViewClient(new WebViewClient() {
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                try {
                    String tempUrl = url;
                    if (tempUrl.startsWith("weixin") || tempUrl.startsWith("ali") ||
                            tempUrl.startsWith("pay://") || tempUrl.startsWith("mqqapi://") || tempUrl.startsWith("tel://")) {
                        if (tempUrl.startsWith("pay://")) {
                            tempUrl = tempUrl.replace("pay://", "https://");
                        }
                        //其他自定义的scheme.
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(tempUrl));
                        startActivity(intent);
                        return true;
                    }//其他自定义的scheme
                } catch (Exception e) {
                    //防止crash (如果手机上没有安装处理某个scheme开头的url的APP, 会导致crash)
                    return false;
                }
                if (TextUtils.isEmpty(url)) {
                    return false;
                }
                if (url.equals("about:blank")) {
                    return true;
                }

                //处理http和https开头的url
                if (url.startsWith("http:") || url.startsWith("https:")) {
                    view.loadUrl(url);
                }

                return true;
            }

            @Override
            public void onLoadResource(WebView view, String url) {
                super.onLoadResource(view, url);
                System.out.println("---onLoadResource---"+url);
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.proceed();
            }
        });

        webView.setWebChromeClient(new EasonWebChromeClient(this){
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress == 100){
                    progressBar.setVisibility(View.GONE);
                }else{
                    progressBar.setVisibility(View.VISIBLE);

                }
                progressBar.setProgress(newProgress);
            }
        });
        fixDirPath();


    }

    private void initData() {
//        HttpHelper.getInstance().getRetrofit().create(LoginApi.class)
//                .getKefu()
//                .compose(RxSchedulers.INSTANCE.io_main())
//                .compose(bindUntilEvent(ActivityEvent.DESTROY))
//                .subscribe(new BaseObserver<List<KefuBean>>(KefuActivity.this,true) {
//                    @Override
//                    protected void onSuccess(List<KefuBean> kefuBeans) {
//                        if(kefuBeans!=null&&kefuBeans.size()>0){
//                            webView.loadUrl(kefuBeans.get(0).url);
//                        }else{
////                            webView.loadUrl("https://vue.livehelp100service.com/chatwindow.aspx?siteId=60003972&planId=e2901f72-a0f0-4c19-960e-6c08bf7594cc");
//                        }
//                    }
//                });
    }

    private void initUI() {
        addLayoutListener(mainRoot);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDomStorageEnabled(true);
        settings.setBuiltInZoomControls(false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
    }

    private void addLayoutListener(View main) {
        main.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect rect = new Rect();
                //1、获取main在窗体的可视区域
                main.getWindowVisibleDisplayFrame(rect);
                //2、获取main在窗体的不可视区域高度，在键盘没有弹起时，main.getRootView().getHeight()调节度应该和rect.bottom高度一样
                int mainInvisibleHeight = main.getRootView().getHeight() - rect.bottom;
                int screenHeight = main.getRootView().getHeight();//屏幕高度
                //3、不可见区域大于屏幕本身高度的1/4：说明键盘弹起了
            }
        });
    }
    private  ValueCallback<Uri> mUploadMsg = null;
    private ValueCallback<Uri[]> mUploadMsgForAndroid5 = null;
    private int REQUEST_CODE_PICK_IMAGE = 0;
    private int REQUEST_CODE_IMAGE_CAPTURE = 1;
    private int  P_CODE_PERMISSIONS = 101;

    private File mSourceFile = null;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK) {
            if (mUploadMsg != null) {
                mUploadMsg.onReceiveValue(null);
            }

            if (mUploadMsgForAndroid5 != null) {         // for android 5.0+
                mUploadMsgForAndroid5.onReceiveValue(null);
            }
            return;
        }
        if(requestCode==REQUEST_CODE_IMAGE_CAPTURE||requestCode==REQUEST_CODE_PICK_IMAGE){
            try {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
                    if (mUploadMsg == null) {
                        return;
                    }

                    String sourcePath = ImageUtil.retrievePath(this, mSourceFile, data);
                    if (TextUtils.isEmpty(sourcePath) || !new File(sourcePath).exists()){
                        return;
                    }
                    Uri uri = Uri.fromFile(new File(sourcePath));
                    mUploadMsg.onReceiveValue(uri);
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    if (mUploadMsgForAndroid5 == null) {        // for android 5.0+
                        return;
                    }
                    String sourcePath = ImageUtil.retrievePath(this, mSourceFile, data);

                    if (TextUtils.isEmpty(sourcePath) || !new File(sourcePath).exists()){
                        return;
                    }
                    Uri uri = Uri.fromFile(new File(sourcePath));
                    mUploadMsgForAndroid5.onReceiveValue(new Uri[]{uri});
                }
            } catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    private void fixDirPath() {
        String path = ImageUtil.getDirPath();
        File file = new File(path);
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    @Override
    public void openFileChooserCallBack(ValueCallback<Uri> uploadMsg, String acceptType) {
        mUploadMsg = uploadMsg;
        showOptions();
    }

    @Override
    public boolean openFileChooserCallBackAndroid5(WebView webView, ValueCallback<Uri[]> filePathCallback, WebChromeClient.FileChooserParams fileChooserParams) {
        mUploadMsgForAndroid5 = filePathCallback;
        showOptions();
        return true;
    }

    class  DialogOnCancelListener implements DialogInterface.OnCancelListener {
        public void onCancel(DialogInterface dialogInterface) {
            restoreUploadMsg();
        }
    }

    private void showOptions() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(KefuActivity.this);
        alertDialog.setOnCancelListener(new DialogOnCancelListener());

        alertDialog.setTitle("请选择操作");
        String[] options = {"相册", "拍照"};

        alertDialog.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if (i == 0) {
                    if (PermissionUtil.isOverMarshmallow()) {
                        if (!PermissionUtil.isPermissionValid(KefuActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                            restoreUploadMsg();
                            requestPermissionsAndroidM();
                            return;
                        }
                    }

                    try {
                        Intent mSourceIntent = ImageUtil.choosePicture();
                        startActivityForResult(mSourceIntent, REQUEST_CODE_PICK_IMAGE);
                    } catch ( Exception e) {
                        e.printStackTrace();
                        restoreUploadMsg();
                    }
                } else {
                    if (PermissionUtil.isOverMarshmallow()) {
                        if (!PermissionUtil.isPermissionValid(KefuActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                            restoreUploadMsg();
                            requestPermissionsAndroidM();
                            return;
                        }

                        if (!PermissionUtil.isPermissionValid(KefuActivity.this, Manifest.permission.CAMERA)) {
                            restoreUploadMsg();
                            requestPermissionsAndroidM();
                            return;
                        }
                    }

                    try {
                        mSourceFile = new File(ImageUtil.getNewPhotoPath());
                        Intent sourceIntent = ImageUtil.takeBigPicture(KefuActivity.this, mSourceFile);
                        startActivityForResult(sourceIntent, REQUEST_CODE_IMAGE_CAPTURE);

                    } catch (Exception e) {
                        e.printStackTrace();
//                        Toast.makeText(applicationContext, "请去\"设置\"中开启本应用的存储访问权限", Toast.LENGTH_SHORT).show()
                        restoreUploadMsg();
                    }
                }
            }

        });
        alertDialog.show();
    }
    private void restoreUploadMsg() {
        if (mUploadMsg != null) {
            mUploadMsg.onReceiveValue(null);
            mUploadMsg = null;

        } else if (mUploadMsgForAndroid5 != null) {
            mUploadMsgForAndroid5.onReceiveValue(null);
            mUploadMsgForAndroid5 = null;
        }
    }


    private void requestPermissionsAndroidM() {
        XXPermissions.with(KefuActivity.this)
                .permission(new String[]{Permission.MANAGE_EXTERNAL_STORAGE,Permission.CAMERA})
                .request(new OnPermissionCallback() {
                    @Override
                    public void onGranted(List<String> permissions, boolean all) {
                        if (all) {
                            try {
                                Intent mSourceIntent = ImageUtil.choosePicture();
                                startActivityForResult(mSourceIntent, REQUEST_CODE_PICK_IMAGE);

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }else{
                            XXPermissions.startPermissionActivity(KefuActivity.this, permissions);
                        }
                    }
                    @Override
                    public void onDenied(List<String> permissions, boolean never) {
                        XXPermissions.startPermissionActivity(KefuActivity.this, permissions);
                    }
                });
    }


}

