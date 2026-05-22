package com.android.auth;

import android.content.Context;
import android.util.Log;

public class LogUtil {
    private static final String TAG = "ai_art";

    public static void d(String tag, String msg) {
        Log.d(tag, "" + msg);
    }

    public static void e(String tag, String msg) {
        Log.e(tag, "" + msg);
    }

    public static void i(String tag, String msg) {
        Log.i(tag, "" + msg);
    }

    public static void init(Context context) {
        Log.d(TAG, "LogUtil: init called from JNI native library");
    }
}