package com.example.jejakbudaya.fragment;

import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.adapter.AdminKunjunganAdapter;
import com.example.jejakbudaya.model.KunjunganMenunggu;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/** Verifikasi Bukti Kunjungan (UC-21): lihat foto, setujui atau tolak. */
public class AdminVerifikasiFragment extends AdminDaftarFragment<KunjunganMenunggu> {

    @Override protected String judul() { return "Verifikasi Kunjungan"; }
    @Override protected String petunjuk() { return "Periksa foto bukti, lalu setujui atau tolak"; }
    @Override protected String pesanKosong() { return "Tidak ada kunjungan yang menunggu verifikasi."; }
    @Override protected String labelTambah() { return null; } // tidak ada tombol tambah

    // Endpoint admin wajib membawa id_admin; dibuat saat dipanggil (session sudah siap)
    @Override
    protected String endpointDaftar() {
        return "kunjungan_menunggu.php?id_admin=" + session.getId();
    }

    @Override
    protected KunjunganMenunggu dariJson(JSONObject o) throws JSONException {
        return new KunjunganMenunggu(o.getInt("id_kunjungan"),
                o.getString("nama_pengguna"), o.getString("nama_lokasi"),
                o.getString("waktu_checkin"), teks(o, "catatan"), teks(o, "foto_url"));
    }

    @Override
    protected RecyclerView.Adapter<?> buatAdapter() {
        return new AdminKunjunganAdapter(daftar, new AdminKunjunganAdapter.Aksi() {
            @Override
            public void setujui(KunjunganMenunggu k) {
                konfirmasi("Setujui kunjungan?",
                        k.namaPengguna + " akan mendapat 10 poin.", "Setujui",
                        () -> verifikasi(k, "DISETUJUI"));
            }

            @Override
            public void tolak(KunjunganMenunggu k) {
                konfirmasi("Tolak kunjungan?",
                        "Bukti kunjungan " + k.namaPengguna + " ditolak tanpa poin.", "Tolak",
                        () -> verifikasi(k, "DITOLAK"));
            }
        });
    }

    private void verifikasi(KunjunganMenunggu k, String status) {
        Map<String, String> p = new HashMap<>();
        p.put("id_kunjungan", String.valueOf(k.id));
        p.put("status", status);
        kirim("kunjungan_verifikasi.php", p, null);
    }
}
