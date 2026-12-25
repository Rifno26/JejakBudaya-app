package com.example.jejakbudaya.fragment;

import android.view.View;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.adapter.AdminBarisAdapter;
import com.example.jejakbudaya.model.KartuBudaya;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Kelola Kartu Budaya: tambah, ubah, hapus kartu untuk game Pasangkan Budaya.
 * Tabel terpisah dari soal_kuis, jadi formnya hanya gambar dan nama -
 * tidak ada pertanyaan atau poin yang tidak relevan untuk game kartu ini.
 */
public class AdminKartuFragment extends AdminDaftarFragment<KartuBudaya> {

    @Override protected String judul() { return "Kelola Kartu Budaya"; }
    @Override protected String petunjuk() { return "Dipakai di game Pasangkan Budaya. Ketuk item untuk mengubah atau menghapus"; }
    @Override protected String pesanKosong() { return "Belum ada kartu. Tekan Tambah Kartu."; }
    @Override protected String labelTambah() { return "Tambah Kartu"; }
    @Override protected String endpointDaftar() { return "kartu_list.php"; }

    @Override
    protected KartuBudaya dariJson(JSONObject o) throws JSONException {
        return new KartuBudaya(o.getInt("id_kartu"), o.getString("gambar"), o.getString("nama"));
    }

    @Override
    protected RecyclerView.Adapter<?> buatAdapter() {
        return new AdminBarisAdapter<>(daftar, new AdminBarisAdapter.Teks<KartuBudaya>() {
            @Override public String judul(KartuBudaya k) { return k.nama; }
            @Override public String sub(KartuBudaya k) { return "Gambar: " + k.gambar; }
            @Override public String deskripsi(KartuBudaya k) { return ""; }
        }, this::menuItem);
    }

    @Override
    protected void saatTambah() {
        formKartu(null);
    }

    private void menuItem(KartuBudaya k) {
        new AlertDialog.Builder(requireContext())
                .setTitle(k.nama)
                .setItems(new String[]{"Ubah", "Hapus"}, (d, which) -> {
                    if (which == 0) {
                        formKartu(k);
                    } else {
                        konfirmasi("Hapus kartu?", "\"" + k.nama + "\" akan dihapus dari game.",
                                "Hapus", () -> {
                                    Map<String, String> p = new HashMap<>();
                                    p.put("id_kartu", String.valueOf(k.id));
                                    kirim("kartu_hapus.php", p, null);
                                });
                    }
                })
                .show();
    }

    private void formKartu(@Nullable KartuBudaya lama) {
        View v = getLayoutInflater().inflate(R.layout.dialog_admin_kartu, null);
        EditText etGambar = v.findViewById(R.id.etGambarKartu);
        EditText etNama = v.findViewById(R.id.etNamaKartu);

        if (lama != null) {
            etGambar.setText(lama.gambar);
            etNama.setText(lama.nama);
        }

        AlertDialog d = new AlertDialog.Builder(requireContext())
                .setTitle(lama == null ? "Tambah Kartu" : "Ubah Kartu")
                .setView(v)
                .setPositiveButton("Simpan", null)
                .setNegativeButton("Batal", null)
                .create();

        d.setOnShowListener(x -> d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String gambar = etGambar.getText().toString().trim();
            String nama = etNama.getText().toString().trim();

            if (gambar.isEmpty()) {
                etGambar.setError("Nama gambar wajib diisi");
                return;
            }
            // Game memuat gambar dari res/drawable, jadi namanya harus benar-benar ada
            if (getResources().getIdentifier(gambar, "drawable",
                    requireContext().getPackageName()) == 0) {
                etGambar.setError("Tidak ada gambar '" + gambar + "' di res/drawable");
                return;
            }
            if (nama.isEmpty()) {
                etNama.setError("Nama wajib diisi");
                return;
            }

            Map<String, String> p = new HashMap<>();
            p.put("gambar", gambar);
            p.put("nama", nama);
            if (lama == null) {
                kirim("kartu_tambah.php", p, d);
            } else {
                p.put("id_kartu", String.valueOf(lama.id));
                kirim("kartu_ubah.php", p, d);
            }
        }));
        tampilkanForm(d);
    }
}
