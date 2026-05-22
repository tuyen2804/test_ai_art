package com.hlt.videomaker;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.util.Log;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

public class VideoMakerApplication extends Application {
    private static final String TAG = "ai_art";
    private static final String ORIGINAL_PKG = "videoeditor.videomaker.videoeditorforyoutube";

    public static String ORIGINAL_SIGN_SHA1 = "";
    private byte[] originalCertBytes = null;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        Log.d(TAG, "VideoMakerApplication: attachBaseContext");
        
        // 1. Load the original InShot signing certificate DER bytes from assets
        try {
            InputStream is = base.getAssets().open("BNDLTOOL.RSA");
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(is);
            originalCertBytes = cert.getEncoded();
            Log.d(TAG, "VideoMakerApplication: Loaded original InShot signing cert bytes successfully! Length: " + originalCertBytes.length);

            // Compute original SHA-1 signature string matching exactly t.g(context)
            MessageDigest digest = MessageDigest.getInstance("SHA1");
            byte[] bArrDigest = digest.digest(originalCertBytes);
            StringBuilder sb2 = new StringBuilder();
            for (int i10 = 0; i10 < bArrDigest.length; i10++) {
                String hexString = Integer.toHexString(bArrDigest[i10] & 0xFF);
                if (hexString.length() < 2) {
                    sb2.append('0');
                }
                sb2.append(hexString.toUpperCase());
                if (i10 != bArrDigest.length - 1) {
                    sb2.append(":");
                }
            }
            ORIGINAL_SIGN_SHA1 = sb2.toString();
            Log.d(TAG, "VideoMakerApplication: Computed InShot SHA-1 dynamic signature: " + ORIGINAL_SIGN_SHA1);
        } catch (Exception e) {
            Log.e(TAG, "VideoMakerApplication: Failed to load original InShot cert bytes", e);
        }

        // 2. Install the global sPackageManager dynamic proxy hook to bypass native JNI signature checks!
        try {
            Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
            Field sPackageManagerField = activityThreadClass.getDeclaredField("sPackageManager");
            sPackageManagerField.setAccessible(true);
            final Object originalIPackageManager = sPackageManagerField.get(null);

            Class<?> iPackageManagerInterface = Class.forName("android.content.pm.IPackageManager");
            Object proxy = Proxy.newProxyInstance(
                activityThreadClass.getClassLoader(),
                new Class<?>[] { iPackageManagerInterface },
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("getPackageInfo".equals(method.getName())) {
                            String packageName = (String) args[0];
                            long flags = 0;
                            if (args[1] instanceof Number) {
                                flags = ((Number) args[1]).longValue();
                            }
                            Log.d(TAG, "IPackageManager Hook: getPackageInfo called for " + packageName + ", flags: " + flags);
                            
                            if (ORIGINAL_PKG.equals(packageName)) {
                                Log.d(TAG, "IPackageManager Hook: INTERCEPTED! Returning original InShot PackageInfo with original signature");
                                // We delegate to base to get a PackageInfo, then inject the original signature!
                                PackageInfo info = null;
                                try {
                                    if (android.os.Build.VERSION.SDK_INT >= 33) {
                                        info = base.getPackageManager().getPackageInfo(
                                            base.getPackageName(), 
                                            android.content.pm.PackageManager.PackageInfoFlags.of(flags)
                                        );
                                    } else {
                                        info = base.getPackageManager().getPackageInfo(base.getPackageName(), (int) flags);
                                    }
                                } catch (Exception e) {
                                    info = new PackageInfo();
                                }
                                info.packageName = ORIGINAL_PKG;
                                if (originalCertBytes != null) {
                                    Signature sig = new Signature(originalCertBytes);
                                    info.signatures = new Signature[] { sig };
                                }
                                return info;
                            }
                        }
                        return method.invoke(originalIPackageManager, args);
                    }
                }
            );
            sPackageManagerField.set(null, proxy);
            Log.d(TAG, "VideoMakerApplication: Global sPackageManager JNI Signature Bypass Proxy installed successfully!");
        } catch (Exception e) {
            Log.e(TAG, "VideoMakerApplication: Failed to install global sPackageManager proxy hook", e);
        }
    }

    @Override
    public String getPackageName() {
        // 3. Smart PackageName Interception:
        // System classes and libraries need the real package name (com.hlt.videomaker).
        // JNI native checks from safe_auth need the original InShot package name (videoeditor.videomaker.videoeditorforyoutube).
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stack) {
            String name = element.getClassName();
            if (name.contains("com.android.auth")) {
                Log.d(TAG, "VideoMakerApplication: getPackageName intercepted for JNI, returning: " + ORIGINAL_PKG);
                return ORIGINAL_PKG;
            }
        }
        return "com.hlt.videomaker";
    }
}
