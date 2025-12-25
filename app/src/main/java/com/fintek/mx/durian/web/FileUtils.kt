package com.fintek.mx.durian.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers

import java.io.File

object FileUtils {

    fun getExternalLogPath(context: Context): String {
        val cachePath = getAbsoluteCachePath(context) + "log" + File.separator
        val file = File(cachePath)
        if (!file.exists()) {
            file.mkdir()
        }
        return cachePath
    }


    private fun getAbsoluteCachePath(context: Context): String {
        return if (Environment.MEDIA_MOUNTED == Environment.getExternalStorageState()
            && context.getExternalFilesDir(null) != null) {
            context.getExternalFilesDir(null)!!.path + File.separator
        } else {
            context.cacheDir.path + File.separator
        }
    }

    fun getDiskCacheDir(context: Context): File? {
        return if (Environment.MEDIA_MOUNTED == Environment.getExternalStorageState()
            || !Environment.isExternalStorageRemovable()) {
            context.externalCacheDir
        } else {
            context.cacheDir
        }
    }

//    /**
//     * 获取文件名
//     */
//    fun getUrlName(url: String): String {
//        return url.substringAfterLast("/")
//    }


    fun installApk(mContext: Context, file: File) {
        val subscribe = Observable.just(file)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe {
                val action = Intent(Intent.ACTION_VIEW)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    action.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    val contentUri = FileProvider.getUriForFile(mContext,
                        mContext.packageName + ".provider", it)
                    action.setDataAndType(contentUri, "application/vnd.android.package-archive")
                } else {
                    action.setDataAndType(Uri.fromFile(it), "application/vnd.android.package-archive")
                    action.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                mContext.startActivity(action)
            }
    }
}