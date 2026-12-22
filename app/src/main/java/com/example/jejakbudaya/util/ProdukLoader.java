package com.example.jejakbudaya.util;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.network.Api;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Menampilkan daftar produk UMKM (nama + harga) di halaman detail lokasi.
 * Hanya untuk lokasi berjenis UMKM; untuk destinasi, bagian produk disembunyikan.
 * Data dari produk_list.php (publik, tanpa id_admin).
 */
public class ProdukLoader {

    public static void muat(Fragment fragment, int idLokasi, String jenis,
                            TextView tvJudul, LinearLayout wadah) {
        if (!"UMKM".equals(jenis)) {
            tvJudul.setVisibility(View.GONE);
            wadah.setVisibility(View.GONE);
            return;
        }
        tvJudul.setVisibility(View.VISIBLE);
        wadah.setVisibility(View.VISIBLE);
        wadah.removeAllViews();
        tambahTeks(wadah, "Memuat produk...");

        Api.get(fragment.requireContext(), "produk_list.php?id_lokasi=" + idLokasi,
                new Api.Callback() {
                    @Override
                    public void onSukses(JSONObject json) throws JSONException {
                        if (fragment.getView() == null) return; // layar sudah ditinggalkan
                        wadah.removeAllViews();
                        JSONArray arr = json.getJSONArray("data");
                        if (arr.length() == 0) {
                            tambahTeks(wadah, "Belum ada produk.");
                            return;
                        }
                        NumberFormat rupiah = NumberFormat.getInstance(new Locale("id", "ID"));
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            String desk = o.isNull("deskripsi") ? "" : o.getString("deskripsi");
                            String teks = o.getString("nama_produk")
                                    + " - Rp " + rupiah.format(o.getInt("harga"));
                            if (!desk.isEmpty()) teks += "\n" + desk;
                            tambahTeks(wadah, teks);
                        }
                    }

                    @Override
                    public void onDitolak(String pesan) {
                        if (fragment.getView() == null) return;
                        wadah.removeAllViews();
                        tambahTeks(wadah, pesan);
                    }

                    @Override
                    public void onGagal(String pesan) {
                        if (fragment.getView() == null) return;
                        wadah.removeAllViews();
                        tambahTeks(wadah, "Produk gagal dimuat. " + pesan);
                    }
                });
    }

    private static void tambahTeks(LinearLayout wadah, String teks) {
        TextView tv = new TextView(wadah.getContext());
        tv.setText(teks);
        tv.setTextSize(14);
        int pad = Math.round(6 * wadah.getResources().getDisplayMetrics().density);
        tv.setPadding(0, pad, 0, pad);
        wadah.addView(tv);
    }
}
