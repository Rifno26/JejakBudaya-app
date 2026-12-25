package com.example.jejakbudaya.network;

import android.content.Context;

import com.example.jejakbudaya.model.DataContoh;
import com.example.jejakbudaya.model.Lokasi;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Satu tempat data lokasi, dipakai bersama oleh Beranda, Peta, dan Rute. */
public class LokasiRepository {

    public interface Callback {
        void onSukses(List<Lokasi> daftar);
        void onGagal(String pesan);
    }

    private static final List<Lokasi> cache = new ArrayList<>();

    // Peta dan Rute memakai ini. Kalau server belum pernah berhasil dimuat,
    // dipakai data contoh supaya layar tidak kosong atau crash.
    public static List<Lokasi> getDaftar() {
        return cache.isEmpty() ? DataContoh.daftarLokasi() : new ArrayList<>(cache);
    }

    public static void muat(Context ctx, Callback cb) {
        Api.get(ctx, "lokasi_list.php", new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) throws JSONException {
                JSONArray arr = json.getJSONArray("data");
                List<Lokasi> baru = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    String foto = o.optString("foto_url", o.optString("gambar", ""));
                    baru.add(new Lokasi(
                            o.getInt("id_lokasi"),
                            o.getString("nama"),
                            o.getString("jenis"),
                            o.isNull("deskripsi") ? "" : o.getString("deskripsi"),
                            o.getDouble("latitude"),
                            o.getDouble("longitude"),
                            o.getInt("radius_checkin"),
                            foto));
                }
                cache.clear();
                cache.addAll(baru);
                cb.onSukses(new ArrayList<>(baru));
            }

            @Override public void onDitolak(String pesan) { cb.onGagal(pesan); }
            @Override public void onGagal(String pesan) { cb.onGagal(pesan); }
        });
    }
}
