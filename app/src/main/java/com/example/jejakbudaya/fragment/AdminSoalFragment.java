package com.example.jejakbudaya.fragment;

import android.view.View;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.adapter.AdminBarisAdapter;
import com.example.jejakbudaya.model.SoalKuis;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Kelola Soal Kuis (UC-20): tambah, ubah, hapus soal tebak gambar. */
public class AdminSoalFragment extends AdminDaftarFragment<SoalKuis> {

    @Override protected String judul() { return "Kelola Soal Kuis"; }
    @Override protected String petunjuk() { return "Ketuk item untuk mengubah atau menghapus"; }
    @Override protected String pesanKosong() { return "Belum ada soal. Tekan Tambah Soal."; }
    @Override protected String labelTambah() { return "Tambah Soal"; }
    @Override protected String endpointDaftar() { return "soal_kuis.php"; }

    @Override
    protected SoalKuis dariJson(JSONObject o) throws JSONException {
        return new SoalKuis(o.getInt("id_soal"), o.getString("gambar"),
                o.getString("pertanyaan"), o.getString("jawaban_benar"), o.getInt("poin"));
    }

    @Override
    protected RecyclerView.Adapter<?> buatAdapter() {
        return new AdminBarisAdapter<>(daftar, new AdminBarisAdapter.Teks<SoalKuis>() {
            @Override public String judul(SoalKuis s) { return s.pertanyaan; }
            @Override public String sub(SoalKuis s) {
                return "Jawaban: " + s.jawabanBenar + " - " + s.poin + " poin";
            }
            @Override public String deskripsi(SoalKuis s) { return "Gambar: " + s.gambar; }
        }, this::menuItem);
    }

    @Override
    protected void saatTambah() {
        formSoal(null);
    }

    private void menuItem(SoalKuis s) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Soal")
                .setItems(new String[]{"Ubah", "Hapus"}, (d, which) -> {
                    if (which == 0) {
                        formSoal(s);
                    } else {
                        konfirmasi("Hapus soal?", "\"" + s.pertanyaan + "\" akan dihapus.",
                                "Hapus", () -> {
                                    Map<String, String> p = new HashMap<>();
                                    p.put("id_soal", String.valueOf(s.id));
                                    kirim("soal_hapus.php", p, null);
                                });
                    }
                })
                .show();
    }

    private void formSoal(@Nullable SoalKuis lama) {
        View v = getLayoutInflater().inflate(R.layout.dialog_admin_soal, null);
        EditText etGambar = v.findViewById(R.id.etGambarSoal);
        EditText etPertanyaan = v.findViewById(R.id.etPertanyaanSoal);
        EditText etJawaban = v.findViewById(R.id.etJawabanSoal);
        EditText etPoin = v.findViewById(R.id.etPoinSoal);

        if (lama == null) {
            etPoin.setText("10");
        } else {
            etGambar.setText(lama.gambar);
            etPertanyaan.setText(lama.pertanyaan);
            etJawaban.setText(lama.jawabanBenar);
            etPoin.setText(String.valueOf(lama.poin));
        }

        AlertDialog d = new AlertDialog.Builder(requireContext())
                .setTitle(lama == null ? "Tambah Soal" : "Ubah Soal")
                .setView(v)
                .setPositiveButton("Simpan", null)
                .setNegativeButton("Batal", null)
                .create();

        d.setOnShowListener(x -> d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String gambar = etGambar.getText().toString().trim().toLowerCase(Locale.ROOT);
            String pertanyaan = etPertanyaan.getText().toString().trim();
            String jawaban = etJawaban.getText().toString().trim();
            int poin;

            if (gambar.isEmpty()) {
                etGambar.setError("Nama gambar wajib diisi");
                return;
            }
            // Kuis memuat gambar dari res/drawable, jadi namanya harus benar-benar ada
            // di aplikasi. Dicek di sini supaya soal tidak tampil tanpa gambar.
            if (getResources().getIdentifier(gambar, "drawable",
                    requireContext().getPackageName()) == 0) {
                etGambar.setError("Tidak ada gambar '" + gambar + "' di res/drawable");
                return;
            }
            if (pertanyaan.isEmpty()) {
                etPertanyaan.setError("Pertanyaan wajib diisi");
                return;
            }
            if (jawaban.isEmpty()) {
                etJawaban.setError("Jawaban wajib diisi");
                return;
            }
            try {
                poin = Integer.parseInt(etPoin.getText().toString().trim());
            } catch (NumberFormatException e) {
                etPoin.setError("Isi dengan angka bulat");
                return;
            }
            if (poin < 1) {
                etPoin.setError("Poin minimal 1");
                return;
            }

            Map<String, String> p = new HashMap<>();
            p.put("gambar", gambar);
            p.put("pertanyaan", pertanyaan);
            p.put("jawaban_benar", jawaban);
            p.put("poin", String.valueOf(poin));
            if (lama == null) {
                kirim("soal_tambah.php", p, d);
            } else {
                p.put("id_soal", String.valueOf(lama.id));
                kirim("soal_ubah.php", p, d);
            }
        }));
        tampilkanForm(d);
    }
}
