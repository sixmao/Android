package com.payment.song.capturedebug;

import android.util.Log;

/** 统一日志出口，logcat tag = dy-capture */
public final class CaptureLog {

    public static final String TAG = "dy-capture";

    private CaptureLog() {}

    public static void i(String msg) {
        Log.i(TAG, msg);
    }

    public static void w(String msg) {
        Log.w(TAG, msg);
    }

    public static void e(String msg) {
        Log.e(TAG, msg);
    }
}