package com.example.jejakbudaya.model;

import android.content.Context;
import com.example.jejakbudaya.R;

public class Lokasi {
    public int id;
    public String nama, jenis, deskripsi, fotoUrl; // jenis: "DESTINASI" atau "UMKM"
    public double latitude, longitude;
    public int radiusMeter; // radius check-in

    public Lokasi(int id, String nama, String jenis, String deskripsi,
                  double latitude, double longitude, int radiusMeter) {
        this(id, nama, jenis, deskripsi, latitude, longitude, radiusMeter, "");
    }

    public Lokasi(int id, String nama, String jenis, String deskripsi,
                  double latitude, double longitude, int radiusMeter, String fotoUrl) {
        this.id = id; this.nama = nama; this.jenis = jenis;
        this.deskripsi = deskripsi; this.latitude = latitude;
        this.longitude = longitude; this.radiusMeter = radiusMeter;
        this.fotoUrl = fotoUrl;
    }

    public int getGambarResId(Context context) {
        if (fotoUrl != null && !fotoUrl.isEmpty() && context != null) {
            int resId = context.getResources().getIdentifier(fotoUrl, "drawable", context.getPackageName());
            if (resId != 0) return resId;
        }

        if (nama == null) return R.drawable.candi;
        String lower = nama.toLowerCase();

        if (lower.contains("keraton")) {
            int resId = context != null ? context.getResources().getIdentifier("keraton", "drawable", context.getPackageName()) : 0;
            return resId != 0 ? resId : R.drawable.candi;
        } else if (lower.contains("taman sari") || lower.contains("tamansari")) {
            int resId = context != null ? context.getResources().getIdentifier("tamansari", "drawable", context.getPackageName()) : 0;
            return resId != 0 ? resId : R.drawable.wayang;
        } else if (lower.contains("batik")) {
            int resId = context != null ? context.getResources().getIdentifier("batik", "drawable", context.getPackageName()) : 0;
            return resId != 0 ? resId : R.drawable.batik;
        } else if (lower.contains("gudeg") || lower.contains("warung")) {
            int resId = context != null ? context.getResources().getIdentifier("gudeg", "drawable", context.getPackageName()) : 0;
            return resId != 0 ? resId : R.drawable.gudeg;
        } else if (lower.contains("ust") || lower.contains("kampus")) {
            int resId = context != null ? context.getResources().getIdentifier("ust", "drawable", context.getPackageName()) : 0;
            return resId != 0 ? resId : R.drawable.candi;
        }

        return "UMKM".equalsIgnoreCase(jenis) ? R.drawable.batik : R.drawable.candi;
    }
}
