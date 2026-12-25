package com.example.jejakbudaya.network;

import android.content.Context;
import android.util.Log;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

/**
 * Pembungkus Volley supaya semua layar memakai pola yang sama.
 * Server selalu membalas {success, message, data}. Hasilnya dipisah menjadi:
 *  - onSukses : success = true
 *  - onDitolak: server menjawab, tetapi success = false (mis. "sudah check-in hari ini")
 *  - onGagal  : tidak bisa terhubung / balasan bukan JSON
 */
public class Api {

    public interface Callback {
        void onSukses(JSONObject json) throws JSONException;
        void onDitolak(String pesan);
        void onGagal(String pesan);
    }

    private static RequestQueue antrian;

    // Satu antrian untuk seluruh aplikasi (lebih hemat daripada membuat baru tiap request)
    private static RequestQueue antrian(Context c) {
        if (antrian == null) antrian = Volley.newRequestQueue(c.getApplicationContext());
        return antrian;
    }

    public static void get(Context c, String endpoint, Callback cb) {
        kirim(c, Request.Method.GET, endpoint, null, 10000, cb);
    }

    public static void post(Context c, String endpoint, Map<String, String> params,
                            int timeoutMs, Callback cb) {
        kirim(c, Request.Method.POST, endpoint, params, timeoutMs, cb);
    }

    private static void kirim(Context c, int method, String endpoint,
                              Map<String, String> params, int timeoutMs, Callback cb) {
        StringRequest req = new StringRequest(method, ApiConfig.BASE_URL + endpoint,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            cb.onSukses(json);
                        } else {
                            cb.onDitolak(json.optString("message", "Permintaan ditolak"));
                        }
                    } catch (JSONException e) {
                        // Kalau sering muncul: lihat respons mentah ini di Logcat
                        Log.e("Api", "Respons tidak bisa dibaca: " + response, e);
                        cb.onGagal("Respons server tidak dapat dibaca");
                    }
                },
                error -> cb.onGagal("Gagal terhubung ke server. "
                        + "Pastikan koneksi aktif dan server menyala.")) {
            @Override
            protected Map<String, String> getParams() {
                return params;
            }
        };
        // Tanpa retry otomatis: mencegah kiriman ganda (mis. check-in terkirim dua kali)
        req.setRetryPolicy(new DefaultRetryPolicy(timeoutMs, 0, 1f));
        antrian(c).add(req);
    }
}
