package com.example.jejakbudaya.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.SoalKuis;
import com.example.jejakbudaya.network.Api;
import com.example.jejakbudaya.network.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Kuis Gambar. Aturan:
 *  - Gambar ditutup 9 kotak (3x3).
 *  - Jawaban salah membuka 1 kotak acak. Jawaban benar membuka semua kotak dan
 *    menambah skor sebesar poin soal.
 *  - Soal gagal (tanpa poin) kalau 9 kotak habis terbuka atau waktu 30 detik habis.
 *  - Permainan selesai setelah semua soal dikerjakan.
 * Tiga fitur pengayaan: high score, timer per soal, dan suara benar/salah.
 */
public class KuisFragment extends Fragment {

    private static final int JUMLAH_KOTAK = 9;
    private static final long DURASI_MS = 30000;

    private final List<SoalKuis> soal = new ArrayList<>();
    private int indeks = 0, skor = 0;
    private boolean[] terbuka = new boolean[JUMLAH_KOTAK];
    private boolean soalSelesai = false;       // soal aktif sudah benar / gagal
    private boolean permainanSelesai = false;
    private boolean skorTerkirim = false;
    private long sisaMs = DURASI_MS;
    private Bundle stateTersimpan;             // state dari rotasi, dipakai setelah soal termuat

    private ProgressBar progress;
    private TextView tvSkor, tvKotak, tvTimer, tvHighScore, tvPertanyaan, tvPesan;
    private TextView tvKosong, tvError;
    private View layoutError, layoutGame;
    private ImageView ivSoal;
    private GridLayout gridKotak;
    private EditText etJawaban;
    private Button btnCek, btnBerikut, btnMainLagi;
    private final View[] kotak = new View[JUMLAH_KOTAK];

    private CountDownTimer timer;
    private final Random acak = new Random();
    private SharedPreferences pref;
    private SessionManager session;

    public KuisFragment() {
        super(R.layout.fragment_kuis);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null && savedInstanceState.containsKey("indeks")) {
            stateTersimpan = savedInstanceState; // layar diputar: pulihkan nanti
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("indeks", indeks);
        out.putInt("skor", skor);
        out.putBooleanArray("terbuka", terbuka);
        out.putBoolean("soalSelesai", soalSelesai);
        out.putBoolean("permainanSelesai", permainanSelesai);
        out.putBoolean("skorTerkirim", skorTerkirim);
        out.putLong("sisaMs", sisaMs);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());
        pref = requireContext().getSharedPreferences("kuis", Context.MODE_PRIVATE);

        progress = view.findViewById(R.id.progressKuis);
        tvSkor = view.findViewById(R.id.tvSkor);
        tvKotak = view.findViewById(R.id.tvKotak);
        tvTimer = view.findViewById(R.id.tvTimer);
        tvHighScore = view.findViewById(R.id.tvHighScore);
        tvPertanyaan = view.findViewById(R.id.tvPertanyaan);
        tvPesan = view.findViewById(R.id.tvPesanKuis);
        tvKosong = view.findViewById(R.id.tvKosongKuis);
        tvError = view.findViewById(R.id.tvErrorKuis);
        layoutError = view.findViewById(R.id.layoutErrorKuis);
        layoutGame = view.findViewById(R.id.layoutGame);
        ivSoal = view.findViewById(R.id.ivSoal);
        gridKotak = view.findViewById(R.id.gridKotak);
        etJawaban = view.findViewById(R.id.etJawaban);
        btnCek = view.findViewById(R.id.btnCekJawaban);
        btnBerikut = view.findViewById(R.id.btnBerikutKuis);
        btnMainLagi = view.findViewById(R.id.btnMainLagi);

        buatKotak();
        perbaruiHighScore();

        btnCek.setOnClickListener(v -> cekJawaban());
        btnBerikut.setOnClickListener(v -> soalBerikutnya());
        btnMainLagi.setOnClickListener(v -> mainLagi());
        view.findViewById(R.id.btnCobaLagiKuis).setOnClickListener(v -> muatSoal());

        muatSoal();
    }

    // ===================== MEMUAT SOAL DARI SERVER =====================

    private void muatSoal() {
        progress.setVisibility(View.VISIBLE);
        layoutGame.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        tvKosong.setVisibility(View.GONE);

        Api.get(requireContext(), "soal_kuis.php", new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) throws JSONException {
                if (getView() == null) return;
                JSONArray arr = json.getJSONArray("data");
                List<SoalKuis> baru = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    baru.add(new SoalKuis(o.getInt("id_soal"), o.getString("gambar"),
                            o.getString("pertanyaan"), o.getString("jawaban_benar"),
                            o.getInt("poin")));
                }
                progress.setVisibility(View.GONE);
                soal.clear();
                soal.addAll(baru);
                if (soal.isEmpty()) {
                    tvKosong.setVisibility(View.VISIBLE);
                    return;
                }
                layoutGame.setVisibility(View.VISIBLE);
                if (stateTersimpan != null) {
                    pulihkan(stateTersimpan);
                    stateTersimpan = null;
                } else {
                    mainLagi();
                }
            }

            @Override public void onDitolak(String pesan) { tampilError(pesan); }
            @Override public void onGagal(String pesan) { tampilError(pesan); }
        });
    }

    private void tampilError(String pesan) {
        if (getView() == null) return;
        progress.setVisibility(View.GONE);
        tvError.setText(pesan);
        layoutError.setVisibility(View.VISIBLE);
    }

    // ===================== KOTAK 3 x 3 =====================

    private void buatKotak() {
        gridKotak.removeAllViews();
        for (int i = 0; i < JUMLAH_KOTAK; i++) {
            View v = new View(requireContext());
            v.setBackgroundColor(Color.parseColor("#8B4513"));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(i / 3, 1f), GridLayout.spec(i % 3, 1f));
            lp.width = 0;
            lp.height = 0;
            lp.setMargins(2, 2, 2, 2);
            gridKotak.addView(v, lp);
            kotak[i] = v;
        }
    }

    private void bukaSatuKotak() {
        List<Integer> tertutup = new ArrayList<>();
        for (int i = 0; i < JUMLAH_KOTAK; i++) if (!terbuka[i]) tertutup.add(i);
        if (tertutup.isEmpty()) return;
        int i = tertutup.get(acak.nextInt(tertutup.size()));
        terbuka[i] = true;
        kotak[i].setVisibility(View.INVISIBLE);
        perbaruiInfo();
    }

    private void bukaSemuaKotak() {
        Arrays.fill(terbuka, true);
        for (View k : kotak) k.setVisibility(View.INVISIBLE);
        perbaruiInfo();
    }

    private boolean semuaTerbuka() {
        for (boolean b : terbuka) if (!b) return false;
        return true;
    }

    private void perbaruiInfo() {
        int n = 0;
        for (boolean b : terbuka) if (b) n++;
        tvSkor.setText("Skor: " + skor);
        tvKotak.setText("Kotak terbuka: " + n + "/" + JUMLAH_KOTAK);
    }

    // ===================== ALUR PERMAINAN =====================

    // Tampilkan soal aktif sesuai state (indeks, terbuka, soalSelesai)
    private void tampilkanSoal() {
        SoalKuis s = soal.get(indeks);
        int resId = getResources().getIdentifier(s.gambar, "drawable",
                requireContext().getPackageName());
        if (resId != 0) {
            ivSoal.setImageResource(resId);
        } else {
            ivSoal.setImageDrawable(null);
            Toast.makeText(requireContext(), "Gambar '" + s.gambar
                    + "' tidak ditemukan di res/drawable", Toast.LENGTH_LONG).show();
        }
        tvPertanyaan.setText("Soal " + (indeks + 1) + " dari " + soal.size()
                + "\n" + s.pertanyaan);
        for (int i = 0; i < JUMLAH_KOTAK; i++) {
            kotak[i].setVisibility(terbuka[i] ? View.INVISIBLE : View.VISIBLE);
        }
        btnBerikut.setText(indeks == soal.size() - 1 ? "Lihat Skor Akhir" : "Soal Berikutnya");
        perbaruiInfo();
        aturTombol();
    }

    private void aturTombol() {
        boolean bisaMenjawab = !soalSelesai && !permainanSelesai;
        etJawaban.setEnabled(bisaMenjawab);
        btnCek.setEnabled(bisaMenjawab);
        btnBerikut.setEnabled(soalSelesai && !permainanSelesai);
        btnMainLagi.setVisibility(permainanSelesai ? View.VISIBLE : View.GONE);
    }

    // Mulai dari awal: dipakai saat pertama masuk dan tombol Main Lagi
    private void mainLagi() {
        batalkanTimer();
        indeks = 0;
        skor = 0;
        soalSelesai = false;
        permainanSelesai = false;
        skorTerkirim = false;
        Arrays.fill(terbuka, false);
        etJawaban.setText("");
        tvPesan.setText("");
        tampilkanSoal();
        mulaiTimer(DURASI_MS);
    }

    private void cekJawaban() {
        if (soalSelesai || permainanSelesai) return;
        String jawab = etJawaban.getText().toString().trim();
        if (jawab.isEmpty()) {
            etJawaban.setError("Isi jawaban dulu");
            return;
        }
        SoalKuis s = soal.get(indeks);
        // tanpa membedakan huruf besar/kecil, spasi di tepi diabaikan
        boolean benar = jawab.equalsIgnoreCase(s.jawabanBenar.trim());

        if (benar) {
            bukaSemuaKotak();
            skor += s.poin;
            soalSelesai = true;
            batalkanTimer();
            tvPesan.setText("Benar! +" + s.poin + " poin");
            suara(R.raw.suara_benar);
        } else {
            bukaSatuKotak();
            etJawaban.setText("");
            suara(R.raw.suara_salah);
            if (semuaTerbuka()) {
                soalSelesai = true;
                batalkanTimer();
                tvPesan.setText("Kotak habis. Jawaban: " + s.jawabanBenar);
            } else {
                tvPesan.setText("Salah, satu kotak terbuka. Coba lagi!");
            }
        }
        perbaruiInfo();
        aturTombol();
    }

    private void soalBerikutnya() {
        if (!soalSelesai || permainanSelesai) return;
        if (indeks < soal.size() - 1) {
            indeks++;
            Arrays.fill(terbuka, false);
            soalSelesai = false;
            etJawaban.setText("");
            tvPesan.setText("");
            tampilkanSoal();
            mulaiTimer(DURASI_MS);
        } else {
            akhirPermainan(true);
        }
    }

    private void waktuHabis() {
        if (soalSelesai || permainanSelesai || getView() == null) return;
        bukaSemuaKotak();
        soalSelesai = true;
        tvPesan.setText("Waktu habis! Jawaban: " + soal.get(indeks).jawabanBenar);
        suara(R.raw.suara_salah);
        aturTombol();
    }

    private void akhirPermainan(boolean tampilDialog) {
        permainanSelesai = true;
        batalkanTimer();
        tvTimer.setText("Waktu: -");

        int maks = 0;
        for (SoalKuis s : soal) maks += s.poin;

        // High score disimpan per akun di perangkat ini
        String kunci = "high_score_" + session.getId();
        int rekorLama = pref.getInt(kunci, 0);
        boolean rekorBaru = skor > rekorLama;
        if (rekorBaru) pref.edit().putInt(kunci, skor).apply();
        perbaruiHighScore();

        tvPesan.setText("Permainan selesai. Skor akhir: " + skor + " dari " + maks);
        aturTombol();

        if (!skorTerkirim) kirimSkor();

        if (tampilDialog) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Permainan selesai")
                    .setMessage("Skor Anda: " + skor + " dari " + maks
                            + (rekorBaru ? "\nRekor baru!" : ""))
                    .setPositiveButton("Main Lagi", (d, w) -> mainLagi())
                    .setNegativeButton("Tutup", null)
                    .show();
        }
    }

    private void kirimSkor() {
        Map<String, String> p = new HashMap<>();
        p.put("id_pengguna", String.valueOf(session.getId()));
        p.put("skor", String.valueOf(skor));
        Api.post(requireContext(), "simpan_hasil_kuis.php", p, 10000, new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) {
                skorTerkirim = true;
            }

            @Override
            public void onDitolak(String pesan) {
                if (getView() != null) {
                    Toast.makeText(requireContext(), pesan, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onGagal(String pesan) {
                if (getView() != null) {
                    Toast.makeText(requireContext(),
                            "Skor belum tersimpan di server (permainan tetap selesai)",
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void perbaruiHighScore() {
        tvHighScore.setText("High score: " + pref.getInt("high_score_" + session.getId(), 0));
    }

    // ===================== PULIHKAN SETELAH ROTASI =====================

    private void pulihkan(Bundle b) {
        indeks = Math.max(0, Math.min(b.getInt("indeks"), soal.size() - 1));
        skor = b.getInt("skor");
        boolean[] t = b.getBooleanArray("terbuka");
        if (t != null && t.length == JUMLAH_KOTAK) terbuka = t.clone();
        soalSelesai = b.getBoolean("soalSelesai");
        permainanSelesai = b.getBoolean("permainanSelesai");
        skorTerkirim = b.getBoolean("skorTerkirim");
        sisaMs = b.getLong("sisaMs", DURASI_MS);

        tampilkanSoal();
        if (permainanSelesai) {
            tvTimer.setText("Waktu: -");
            tvPesan.setText("Permainan selesai. Skor akhir: " + skor);
        } else if (soalSelesai) {
            tvPesan.setText("Jawaban: " + soal.get(indeks).jawabanBenar);
        } else {
            mulaiTimer(sisaMs > 0 ? sisaMs : DURASI_MS);
        }
    }

    // ===================== TIMER =====================

    private void mulaiTimer(long ms) {
        batalkanTimer();
        sisaMs = ms;
        tvTimer.setText("Waktu: " + ((ms + 999) / 1000));
        timer = new CountDownTimer(ms, 1000) {
            @Override
            public void onTick(long sisa) {
                sisaMs = sisa;
                if (getView() != null) tvTimer.setText("Waktu: " + ((sisa + 999) / 1000));
            }

            @Override
            public void onFinish() {
                sisaMs = 0;
                if (getView() != null) tvTimer.setText("Waktu: 0");
                waktuHabis();
            }
        }.start();
    }

    private void batalkanTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    // ===================== SUARA =====================

    private void suara(int resId) {
        try {
            MediaPlayer mp = MediaPlayer.create(requireContext(), resId);
            if (mp == null) return;
            mp.setOnCompletionListener(MediaPlayer::release); // lepas setelah selesai
            mp.start();
        } catch (Exception ignored) { }
    }

    // ===================== LIFECYCLE =====================

    @Override
    public void onResume() {
        super.onResume();
        // lanjutkan timer yang dijeda saat aplikasi ke background
        if (layoutGame != null && layoutGame.getVisibility() == View.VISIBLE
                && !soal.isEmpty() && !soalSelesai && !permainanSelesai && sisaMs > 0
                && timer == null) {
            mulaiTimer(sisaMs);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        batalkanTimer(); // waktu tidak berjalan saat layar tidak aktif
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        batalkanTimer();
    }
}
