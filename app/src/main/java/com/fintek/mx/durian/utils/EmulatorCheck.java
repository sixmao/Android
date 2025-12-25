package com.fintek.mx.durian.utils;

import android.content.Context;
import android.os.Build;
import android.telephony.TelephonyManager;

public class EmulatorCheck {

    public static boolean isEmulator(Context context) {
        String brand = Build.BRAND;
        String device = Build.DEVICE;
        String product = Build.PRODUCT;
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;

        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        String phoneNumber = null;
        String operatorName = null;
        try {
            if (telephonyManager != null) {
                phoneNumber = telephonyManager.getLine1Number();
                operatorName = telephonyManager.getNetworkOperatorName();
            }
        } catch (SecurityException e) {
            // Handle the exception if needed
        }

        return (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.toLowerCase().contains("vbox")
                || Build.FINGERPRINT.toLowerCase().contains("test-keys")
                || brand.contains("generic")
                || device.contains("generic")
                || product.contains("sdk")
                || product.contains("google_sdk")
                || product.contains("sdk_x86")
                || product.contains("vbox86p")
                || manufacturer.contains("Genymotion")
                || model.contains("Emulator")
                || model.contains("Android SDK built for x86")
                || (phoneNumber != null && phoneNumber.equals("15555215554"))
                || (operatorName != null && operatorName.equals("Android")));
    }
}
