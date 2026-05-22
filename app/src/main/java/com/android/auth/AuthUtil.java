package com.android.auth;

import android.util.Log;

public class AuthUtil {
    private static final String TAG = "ai_art";

    static {
        try {
            Log.d(TAG, "AuthUtil: Loading native libc++_shared dependency library...");
            System.loadLibrary("c++_shared");
            Log.d(TAG, "AuthUtil: Loading native safe_auth library...");
            System.loadLibrary("safe_auth");
            Log.d(TAG, "AuthUtil: Native safe_auth library loaded successfully!");
        } catch (Throwable th) {
            Log.e(TAG, "AuthUtil: Failed to load native safe_auth library", th);
        }
    }

    public static synchronized String getDecodeText(String str) {
        try {
            return nativeGetDecodeText(str);
        } catch (Throwable th) {
            Log.e(TAG, "AuthUtil: nativeGetDecodeText execution error", th);
            return str;
        }
    }

    public static synchronized String getEncodeText(String str) {
        try {
            return nativeGetEncodeText(str);
        } catch (Throwable th) {
            Log.e(TAG, "AuthUtil: nativeGetEncodeText execution error", th);
            return str;
        }
    }

    public static synchronized String getRawSignedText(String str) {
        try {
            return nativeGetRawSignedText(str);
        } catch (Throwable th) {
            Log.e(TAG, "AuthUtil: nativeGetRawSignedText execution error", th);
            return str;
        }
    }

    public static long getTimeStamp() {
        return System.currentTimeMillis();
    }

    public static native String nativeGetDecodeText(String str);

    public static native String nativeGetEncodeText(String str);

    public static native String nativeGetRawSignedText(String str);
}
