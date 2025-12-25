package com.fintek.mx.durian.web

import android.animation.ValueAnimator
import android.graphics.Path
import android.graphics.PathMeasure
import android.view.View
import com.fintek.mx.durian.customview.ToastUtil

/**
 *  View相关的扩展方法
 */

fun View.click(function: (view: View) -> Unit) = setOnClickListener { function(it) }

fun View.longClick(function: (view: View) -> Boolean) = setOnLongClickListener { function(it) }

fun View.halfWidth() = width / 2f

fun View.halfHeight() = height / 2f


fun View.hide(isGone: Boolean = true) {
    visibility = if (isGone) View.GONE else View.INVISIBLE
}

fun View.show() {
    visibility = View.VISIBLE
}

fun View.isVisible(): Boolean {
    return visibility == View.VISIBLE
}

fun String.toast() {
    ToastUtil.showText(this)
}

fun View.getArcListener(path: Path): ValueAnimator.AnimatorUpdateListener {
    val point = FloatArray(2)
    val pathMeasure = PathMeasure(path, false)
    return ValueAnimator.AnimatorUpdateListener { animation ->
        val value = animation.animatedFraction
        pathMeasure.getPosTan(pathMeasure.length * value, point, null)
        translationX = point[0]
        translationY = point[1]
    }
}