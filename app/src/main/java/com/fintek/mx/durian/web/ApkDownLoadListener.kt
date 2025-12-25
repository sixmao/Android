package com.fintek.mx.durian.web

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.view.View
import androidx.core.content.FileProvider
import com.liulishuo.okdownload.DownloadTask
import com.liulishuo.okdownload.SpeedCalculator
import com.liulishuo.okdownload.core.breakpoint.BlockInfo
import com.liulishuo.okdownload.core.breakpoint.BreakpointInfo
import com.liulishuo.okdownload.core.cause.EndCause
import com.liulishuo.okdownload.core.listener.DownloadListener4WithSpeed
import com.liulishuo.okdownload.core.listener.assist.Listener4SpeedAssistExtend
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import java.io.File

class ApkDownLoadListener(private val mContext: Context, private val mDialog: NumProgressDialog)
    : DownloadListener4WithSpeed() {

    private var totalLength: Long = 0

    override fun taskStart(task: DownloadTask) {
        mDialog.show()
    }

    override fun connectStart(task: DownloadTask, blockIndex: Int, requestHeaderFields: Map<String, List<String>>) {
        println("connectStart------")
    }

    override fun connectEnd(task: DownloadTask, blockIndex: Int, responseCode: Int, responseHeaderFields: Map<String, List<String>>) {
        println("connectEnd------")
    }

    override fun infoReady(task: DownloadTask, info: BreakpointInfo, fromBreakpoint: Boolean, model: Listener4SpeedAssistExtend.Listener4SpeedModel) {
        totalLength = info.totalLength

        println("totalLength------"+totalLength)
    }

    override fun progressBlock(task: DownloadTask, blockIndex: Int, currentBlockOffset: Long, blockSpeed: SpeedCalculator) {

    }

    override fun progress(task: DownloadTask, currentOffset: Long, taskSpeed: SpeedCalculator) {
        println("currentOffset------"+currentOffset)
        val percent = (currentOffset.toFloat() / totalLength * 100).toInt()
        mDialog.setProgress(percent)

    }

    override fun blockEnd(task: DownloadTask, blockIndex: Int, info: BlockInfo, blockSpeed: SpeedCalculator) {

    }

    override fun taskEnd(task: DownloadTask, cause: EndCause, realCause: Exception?, taskSpeed: SpeedCalculator) {
        if (realCause != null) {
            return
        }
        if (task.file == null || !task.file!!.exists()) {
            "文件不存在".toast()
            return
        }
        mDialog.setAction("点击安装", View.OnClickListener {
            installApk(task.file!!)
        })
        FileUtils.installApk(mContext, task.file!!)
//        installApk(task.file!!)
    }

    private fun installApk(file: File) {
        Observable.just(file)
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
