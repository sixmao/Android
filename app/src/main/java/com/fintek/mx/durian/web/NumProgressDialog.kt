package com.fintek.mx.durian.web

import android.app.Dialog
import android.content.Context
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import com.fintek.mx.durian.R

/**
 *
 */
class NumProgressDialog(context: Context, isCancelable: Boolean = true,
                        theme: Int = R.style.BaseDialogTheme) : Dialog(context, theme) {


    /******************************************************************************************************/
    /**                             对外API                                                               **/
    /******************************************************************************************************/
    fun setProgress(progress: Int) {
       var numberProgressBar = findViewById<ProgressBar>(R.id.numberProgressBar)
        numberProgressBar.progress = progress
    }

    fun setAction(actionName: String, listener: View.OnClickListener) {
        val btn = findViewById<Button>(R.id.btnAction)
        btn.show()
        btn.text = actionName
        btn.setOnClickListener(listener)
    }

    /******************************************************************************************************/
    /**                             内部实现                                                              **/
    /******************************************************************************************************/


    init {
        //设置是否可取消
        setCancelable(isCancelable)
        setCanceledOnTouchOutside(isCancelable)
        setContentView(R.layout.dialog_num_progress)

    }
}