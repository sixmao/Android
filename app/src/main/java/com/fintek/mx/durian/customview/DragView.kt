package com.fintek.mx.durian.customview;

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.Scroller


class DragView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0)
    : LinearLayout(context, attrs, defStyleAttr) {

     var mStartX: Float = 0.toFloat()
     var mStartY: Float = 0.toFloat()
    //    private lateinit var mScroller: Scroller
    private val mScroller: Scroller by lazy {
        var scroller = Scroller(context  )
        scroller.setFriction(5f)
        scroller
    }
    private var isFirst: Boolean = true

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        return super.onInterceptTouchEvent(ev)
    }

    val DIS = 15  //UP和DOWN的距离大于这个界限 判断为滑动

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        //点击 ACTION_DOWN 在子view 里面 则分发事件 在子view外面 则不响应事件
        if (ev.action == MotionEvent.ACTION_DOWN &&
                !isTouchPointInView(getChildAt(0), ev.rawX.toInt(), ev.rawY.toInt())) {
            return false
        }
        return super.dispatchTouchEvent(ev)
    }

    /**
     * 第一次移动完成后，我们不需要再去拿开始的位置了，否则造成View重新移动的最起始的位置。
     */
    var diffy = 0f
    var diffx = 0f
    var thisStartY = 0f
    var thisStartX = 0f
    var isTouching = false
    var lastTouchY = 0F
    var lastTouchYTime = 0L
    var isUp = false
    var v = 0f
    var time = 1500
    var touchDownX = 0f
    var touchDownY = 0f
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val action = event.action
        log("CusScrollerView onTouchEvent $action ")
        when (action) {
            MotionEvent.ACTION_DOWN -> {
                isTouching = true
                thisStartY = event.y
                thisStartX = event.x
//                diffy = event.y - thisStartY
                if (!mScroller.isFinished) {
                    mScroller.abortAnimation()
                }
                touchDownX = event.x
                touchDownY = event.y
//                Log.e("ACTION_DOWN", "scrollY $scrollY  mStartY $mStartY  thisStartY $thisStartY ")
            }
            MotionEvent.ACTION_MOVE -> {
                log("ACTION_MOVE onTouchEvent $action ")
                diffy = event.y - thisStartY
                diffx = event.x - thisStartX
                //设置 拖动边界
                var shouldScrollY: Int = if (-mStartY - diffy >= 0) {
                    0
                } else if (Math.abs(-mStartY - diffy) >= height - getChildAt(0).height) {
                    -(height - getChildAt(0).height)
                } else {
                    (-mStartY - diffy).toInt()
                }
                var shouldScrollX:Int = (-mStartX - diffx).toInt()
                if (shouldScrollX >= 0) {
                    shouldScrollX =0
                }else if (Math.abs(shouldScrollX) >= width - getChildAt(0).width) {
                    shouldScrollX = -(width - getChildAt(0).width)
                }
                scrollTo(shouldScrollX, (shouldScrollY))
//                Log.e("ACTION_MOVE", " diffy $diffy event.y ${event.y}  scrollY ${scrollY} height $height getChildAt(0).height${getChildAt(0).height}")
//                var thisTouchY = event.y
//                var now = System.currentTimeMillis()
//                v = (thisTouchY - lastTouchY) / (now - lastTouchYTime)
//                isUp = thisTouchY <= lastTouchY
//                lastTouchY = thisTouchY
//                lastTouchYTime = now
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                mStartX = -scrollX.toFloat()
                mStartY = (-scrollY).toFloat()
                var length = v * time * 0.2
//                var dest = if(isUp)length else -length
                var dest = -length.toFloat()

//                getChildAt(0).getDrawingRect(rect)
//                Log.e("ACTION_UP", " rect ${rect.top} ${rect.bottom}  ${rect.left} ${rect.right} " +
//                        "${isTouchPointInView(getChildAt(0), event.rawX.toInt(), event.rawY.toInt())} ")
                isTouching = false
                lastScrollY = scrollY
//                Log.e("ACTION_UP", " mStartY $mStartY  lastScrollY $lastScrollY")
//                smoothScroll(dest.toInt(), time)
            }
        //第一次移动完成
//            isFirst = false

        }
        if (action == MotionEvent.ACTION_UP
                && isTouchPointInView(getChildAt(0), event.rawX.toInt(), event.rawY.toInt())
                && calDistance(touchDownX, touchDownY, event.x, event.y) <= DIS) {
            listener?.click()
        }
        return true
    }

    var lastScrollY = 0


    override fun computeScroll() {
        super.computeScroll()
        if (mScroller.computeScrollOffset()) {
//            Log.e("computeScroll", " ${mScroller.currY} timePassed ${mScroller.timePassed()} ")
            mStartY = (-mScroller.currY).toFloat()
            if (scrollY >= 0) {
                //到达 上 边界
                if (!mScroller.isFinished) {
                    mScroller.abortAnimation()
                    scrollTo(0, 0)
//                    var leftLength = Math.abs(v * time * 0.12) + lastScrollY
//                    var leftLength = Math.abs(v * time * 0.12) * (time - mScroller.timePassed()) / time * 0.8
//                    Log.e("到达上边界", "  v*time*0.12 ${v * time * 0.12}  ${lastScrollY} ${mScroller.timePassed()}  ${mScroller.duration}")
//                    if (Math.abs(leftLength) > 55) {//剩余距离太小就不反弹了
//                        smoothScroll((-leftLength).toInt(), time - mScroller.timePassed())
//                    }
                }
//                mScroller.get
            } else if (Math.abs(scrollY) >= height - getChildAt(0).height) {
                //到达 下 边界 00
                if (!mScroller.isFinished) {
                    mScroller.abortAnimation()
                    scrollTo(0, getChildAt(0).height - height)
//                    var leftLength = Math.abs(v * time * 0.12) * (time - mScroller.timePassed()) / time * 0.8
//                    Log.e("到达下=====边界", "  v*time*0.12 ${v * time * 0.12}  ${lastScrollY} ${mScroller.timePassed()}  ${mScroller.duration}")
//                    if (Math.abs(leftLength) > 55) {//剩余距离太小就不反弹了
//                        smoothScroll((leftLength).toInt(), time - mScroller.timePassed())
//                    }
                }
            } else {
                scrollTo(mScroller.currX, mScroller.currY)
            }
            postInvalidate()
        }
    }

//    override fun computeScroll() {
//        super.computeScroll()
//        if (mScroller.computeScrollOffset()) {
//            Log.e("computeScroll", " ${mScroller.currY} timePassed ${mScroller.timePassed()} ")
//            mStartY = (-mScroller.currY).toFloat()
//            scrollTo(mScroller.currX, mScroller.currY)
//            postInvalidate()
//        }
//    }

    private fun smoothScroll(destY: Int, duration: Int) {
        mScroller.startScroll(0, scrollY, 0, destY, duration)
//        mScroller.setFriction(5f)
        invalidate()
    }


    private fun isTouchPointInView(view: View?, x: Int, y: Int): Boolean {
        if (view == null) {
            return false
        }
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        val left = location[0]
        val top = location[1]
        val right = left + view.measuredWidth
        val bottom = top + view.measuredHeight
        //view.isClickable() &&
        return (y in top..bottom && x in left..right)
    }

    fun fling() {
//        Log.e("==", "==========fling========")
        mScroller.fling(0, scrollY, 10, 10, 10, 100, 10, 100)
    }

    fun log(string: String) {
        Log.e("=======", string)
    }

    interface OnChildDownListener {
        fun click()
    }

    var listener: OnChildDownListener? = null


    fun calDistance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        var dx = x1 - x2
        var dy = y1 - y2
        var dis = dx * dx + dy * dy
        return Math.sqrt(dis.toDouble()).toFloat()
    }
}