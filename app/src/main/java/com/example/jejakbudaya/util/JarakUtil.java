package com.example.jejakbudaya.util;

import android.location.Location;

import com.example.jejakbudaya.model.Lokasi;

import java.util.Locale;

public class JarakUtil {

    // Jarak garis lurus dua titik koordinat, dalam meter
    public static float hitungMeter(double lat1, double lon1, double lat2, double lon2) {
        float[] hasil = new float[1];
        Location.distanceBetween(lat1, lon1, lat2, lon2, hasil);
        return hasil[0];
    }

    public static String format(float meter) {
        return meter < 1000
                ? Math.round(meter) + " m"
                : String.format(Locale.US, "%.2f km", meter / 1000);
    }

    // UC-22: validasi jarak check-in
    public static boolean dalamRadius(double latUser, double lonUser, Lokasi tujuan) {
        return hitungMeter(latUser, lonUser, tujuan.latitude, tujuan.longitude)
                <= tujuan.radiusMeter;
    }
}
