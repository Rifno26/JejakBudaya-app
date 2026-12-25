package com.example.jejakbudaya.network;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences pref;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences("sesi", Context.MODE_PRIVATE);
    }

    public void simpan(int id, String nama, String peran) {
        pref.edit().putInt("id", id).putString("nama", nama).putString("peran", peran).apply();
    }

    public int getId() { return pref.getInt("id", 0); }
    public String getNama() { return pref.getString("nama", ""); }
    public String getPeran() { return pref.getString("peran", "WISATAWAN"); }
    public boolean sudahLogin() { return getId() > 0; }
    public void keluar() { pref.edit().clear().apply(); }
}
