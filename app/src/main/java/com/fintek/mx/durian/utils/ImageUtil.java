package com.fintek.mx.durian.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;


public class ImageUtil {

    private static final String TAG = "ImageUtil";

    /**
     * go for Album.
     */
    public static Intent choosePicture() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        return Intent.createChooser(intent, null);
    }

    /**
     * go for camera.
     */
    public static Intent takeBigPicture(Context context, File cameraPhoto) {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        /*获取当前系统的android版本号*/
        int currentVersion = Build.VERSION.SDK_INT;
        if (currentVersion < 24) {
            intent.putExtra(MediaStore.EXTRA_OUTPUT, newPictureUri(cameraPhoto));
        } else {
            ContentValues contentValues = new ContentValues(1);
            contentValues.put(MediaStore.Images.Media.DATA, cameraPhoto.getPath());
            Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, uri);

            Uri photoUri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", cameraPhoto);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
        }
        return intent;
    }

    public static String getDirPath() {
        return Environment.getExternalStorageDirectory().getPath() + "/UploadImage";
    }


    public static String getNewPhotoPath() {
        return getDirPath() + "/" + System.currentTimeMillis() + ".jpg";
    }


    public static String retrievePath(Context context, File sourceFile, Intent dataIntent) {
        String picPath = null;
        try {
            Uri uri;
            if (dataIntent != null) {
                uri = dataIntent.getData();
                if (uri != null) {
                    System.out.println("uri-uri---"+uri);
                    picPath = ContentUtil.getPath(context, uri);
                    System.out.println("picPath----"+picPath);

                }
                Log.w(TAG, String.format("retrievePath failed from dataIntent:%s, extras:%s", dataIntent, dataIntent.getExtras()));
                return picPath;
            }

            if (sourceFile != null) {

                if (sourceFile.exists())
                    return sourceFile.getPath();


               /* if (uri != null) {
                    String scheme = uri.getScheme();
                    if (scheme != null && scheme.startsWith("file")) {
                        picPath = uri.getPath();
                    }
                }
                if (!TextUtils.isEmpty(picPath)) {
                    File file = new File(picPath);
                    if (!file.exists() || !file.isFile()) {
                        Log.w(TAG, String.format("retrievePath file not found from sourceIntent path:%s", picPath));
                    }
                }*/
            }
            return picPath;
        } catch (Exception e) {
            e.printStackTrace();
            return picPath;
        } finally {
            Log.d(TAG, "retrievePath(" + dataIntent + ") ret: " + picPath);
        }
    }

    private static Uri newPictureUri(File file) {
        return Uri.fromFile(file);
    }

    private static boolean isFileExists(String path) {
        if (TextUtils.isEmpty(path)) {
            return false;
        }
        File f = new File(path);
        return f.exists();
    }

    /**
     * Gets the corresponding path to a file from the given content:// URI
     *
     * @param selectedVideoUri The content:// URI to find the file path from
     * @param contentResolver  The content resolver to use to perform the query.
     * @return the file path as a string
     */
    public static File getFilePathFromContentUri(Uri selectedVideoUri,
                                                 ContentResolver contentResolver) {
        try {
            String res = null;
            String[] proj = {MediaStore.Images.Media.DATA};
            Cursor cursor = contentResolver.query(selectedVideoUri, proj, null, null, null);
            if (cursor.moveToFirst()) {
                int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                res = cursor.getString(column_index);
            }
            cursor.close();
            return new File(res);

        } catch (Exception e) {
            return null;
        }
    }

    public static boolean saveImageToGallery(Context context, Bitmap bmp, String name) {
        // 首先保存图片
        String storePath = Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "dearxy";
        File appDir = new File(storePath);
        if (!appDir.exists()) {
            boolean mkdirs = appDir.mkdirs();
            Log.e("=====", "mkdirs " + mkdirs);
        }
//        String fileName = System.currentTimeMillis() + ".jpg";
        File file = new File(appDir, name);
        try {
            FileOutputStream fos = new FileOutputStream(file);
            //通过io流的方式来压缩保存图片
            boolean isSuccess = bmp.compress(Bitmap.CompressFormat.JPEG, 60, fos);
            fos.flush();
            fos.close();

            //把文件插入到系统图库
            MediaStore.Images.Media.insertImage(context.getContentResolver(),
                    file.getAbsolutePath(), name, null);
            //保存图片后发送广播通知更新数据库
            Uri uri = ContentUtil.getUriFromFile(context, appDir);
            context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri));
            Toast.makeText(context.getApplicationContext(), "图片保存成功！", Toast.LENGTH_SHORT).show();
            return isSuccess;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void getBitmapByNetUrl(String imgUrl, GetNetBitmapResCallBack bitmapResCallBack) {
        new Thread(new Runnable() {
            Bitmap bitmap = null;

            @Override
            public void run() {
                if (TextUtils.isEmpty(imgUrl)) {
                    bitmapResCallBack.resCallBack(bitmap);
                    return;
                }
                String mImgUrl = imgUrl;
                String begin=imgUrl.substring(0, 5);
                if (imgUrl.length() > 6 && !"http:".equals(begin)) {
                    mImgUrl="http:"+imgUrl;
                }
                URL url = null;
                try {
                    url = new URL(mImgUrl);
                    InputStream is = null;
                    BufferedInputStream bis = null;
                    try {
                        is = url.openConnection().getInputStream();
                        bis = new BufferedInputStream(is);
                        bitmap = BitmapFactory.decodeStream(bis);

                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                } finally {
                    bitmapResCallBack.resCallBack(bitmap);
                }

            }
        }).start();
    }

    public interface GetNetBitmapResCallBack {
        void resCallBack(Bitmap bitmap);
    }
}
