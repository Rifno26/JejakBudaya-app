package com.example.jejakbudaya.network;

import android.os.Build;

public class ApiConfig {
    // Android Emulator menggunakan 10.0.2.2 untuk mengakses localhost laptop
    public static final String EMULATOR_URL = "http://10.0.2.2/jejakbudaya_api/";

    // HP fisik menggunakan IP Wi-Fi laptop saat ini (Hotspot laptop / Local Area Connection* 2)
    public static final String HP_FISIK_URL = "http://192.168.137.1/jejakbudaya_api/";

    // Otomatis memilih URL sesuai perangkat (Emulator vs HP Fisik)
    public static final String BASE_URL = isEmulator() ? EMULATOR_URL : HP_FISIK_URL;

    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MODEL.contains("sdk_gphone")
                || Build.PRODUCT.contains("sdk_gphone")
                || Build.PRODUCT.contains("google_sdk")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.BRAND.startsWith("generic")
                || Build.DEVICE.startsWith("generic");
    }
}
