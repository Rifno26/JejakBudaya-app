package com.example.jejakbudaya.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.widget.Toast;
import com.example.jejakbudaya.R;
import com.example.jejakbudaya.network.Api;
import com.example.jejakbudaya.network.SessionManager;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Game "Pasangkan Budaya" (memory card): balik dua kartu, cocokkan FOTO dengan NAMA-nya.
 *
 * Aturan:
 *  - Cocok  : +10 poin, ditambah +5 untuk setiap kombo berturut-turut (kombo = pasangan
 *             benar tanpa diselingi kesalahan).
 *  - Salah  : -2 poin (skor tidak turun di bawah 0), kombo kembali ke 0.
 *  - Waktu  : 15 detik per pasangan; timer mulai saat kartu pertama dibalik.
 *  - Selesai: semua pasangan ditemukan (sisa waktu jadi bonus 1 poin/detik) atau waktu habis.
 *  - Skor tertinggi disimpan di perangkat (SharedPreferences).
 *
 * Isi kartu diambil dari soal_kuis.php (gambar = nama drawable, jawaban_benar = nama).
 * Kalau server tidak terjangkau, dipakai soal bawaan supaya game tetap bisa dimainkan.
 */
public class PasangkanBudayaFragment extends Fragment {

    private static final int MAKS_PASANG = 6;
    private static final int KOLOM = 4;
    private static final long WAKTU_PER_PASANG_MS = 15000;
    private static final long JEDA_SALAH_MS = 800;

    private static final int TUTUP = 0, TERBUKA = 1, COCOK = 2;

    // Kartu bawaan kalau server tidak bisa dihubungi: {nama drawable, nama tampilan}
    private static final String[][] BAWAAN = {
            {"batik", "Batik"}, {"gudeg", "Gudeg"}, {"candi", "Candi"}, {"wayang", "Wayang"}
    };

    private static class Kartu {
        final String gambar, nama;
        final int pasang;          // dua kartu (gambar + nama) berbagi nomor pasang yang sama
        final boolean isGambar;
        int status = TUTUP;
        View tampilan;

        Kartu(String gambar, String nama, int pasang, boolean isGambar) {
            this.gambar = gambar;
            this.nama = nama;
            this.pasang = pasang;
            this.isGambar = isGambar;
        }
    }

    private final List<Kartu> deck = new ArrayList<>();
    private final List<Kartu> terbuka = new ArrayList<>(); // kartu yang sedang dibalik (maks. 2)
    private List<String[]> sumberSemua;                    // kumpulan soal untuk "Main Lagi"

    private int skor, langkah, kombo, pasanganCocok;
    private long sisaMs;
    private boolean mulai, selesai, terkunci, dariServer;
    private SessionManager session;
    private boolean skorTerkirim;

    private CountDownTimer timer;
    private MediaPlayer suara;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView tvSkor, tvLangkah, tvWaktu, tvHigh, tvInfo, tvSumber;
    private ProgressBar progress;
    private GridLayout grid;

    // ===================== SIKLUS HIDUP =====================

    @Override
    public void onCreate(@Nullable Bundle b) {
        super.onCreate(b);
        // Pulihkan permainan setelah layar diputar
        if (b != null && b.getStringArray("gambar") != null) {
            String[] g = b.getStringArray("gambar");
            String[] nm = b.getStringArray("nama");
            int[] ps = b.getIntArray("pasang");
            boolean[] ig = b.getBooleanArray("isGambar");
            int[] st = b.getIntArray("status");
            if (g != null && nm != null && ps != null && ig != null && st != null) {
                for (int i = 0; i < g.length; i++) {
                    Kartu k = new Kartu(g[i], nm[i], ps[i], ig[i]);
                    k.status = st[i];
                    if (k.status == COCOK) pasanganCocok++;
                    deck.add(k);
                }
                pasanganCocok /= 2; // tiap pasangan dihitung dua kartu
                skor = b.getInt("skor");
                langkah = b.getInt("langkah");
                kombo = b.getInt("kombo");
                sisaMs = b.getLong("sisaMs");
                mulai = b.getBoolean("mulai");
                selesai = b.getBoolean("selesai");
                dariServer = b.getBoolean("dariServer");
            }
        }
    }

    public PasangkanBudayaFragment() {
        super(R.layout.fragment_pasangkan_budaya);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());
        tvSkor = view.findViewById(R.id.tvSkorMemori);
        tvLangkah = view.findViewById(R.id.tvLangkahMemori);
        tvWaktu = view.findViewById(R.id.tvWaktuMemori);
        tvHigh = view.findViewById(R.id.tvHighMemori);
        tvInfo = view.findViewById(R.id.tvInfoMemori);
        tvSumber = view.findViewById(R.id.tvSumberMemori);
        progress = view.findViewById(R.id.progressMemori);
        grid = view.findViewById(R.id.gridKartu);
        Button btnMainLagi = view.findViewById(R.id.btnMainLagiMemori);

        btnMainLagi.setOnClickListener(v -> mainLagi());

        if (deck.isEmpty()) {
            muatSoal();
        } else {
            bangunGrid();
            tvSumber.setText(dariServer ? "Kartu dari server" : "Kartu bawaan (server tidak terhubung)");
            tvInfo.setText(selesai ? "Permainan selesai. Tekan Main Lagi."
                    : "Lanjutkan, cari pasangan berikutnya!");
            perbaruiStatus();
            if (!selesai && pasanganCocok == deck.size() / 2) selesaiGame(true);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Timer dihentikan saat layar tidak tampil (onPause), dilanjutkan dari sisa waktu
        if (mulai && !selesai && !deck.isEmpty() && getView() != null
                && pasanganCocok < deck.size() / 2) {
            mulaiTimer();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        batalTimer();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        if (deck.isEmpty()) return;
        int n = deck.size();
        String[] g = new String[n], nm = new String[n];
        int[] ps = new int[n], st = new int[n];
        boolean[] ig = new boolean[n];
        for (int i = 0; i < n; i++) {
            Kartu k = deck.get(i);
            g[i] = k.gambar;
            nm[i] = k.nama;
            ps[i] = k.pasang;
            ig[i] = k.isGambar;
            // Kartu yang baru dibalik dan belum dinilai dikembalikan menghadap bawah
            st[i] = k.status == TERBUKA ? TUTUP : k.status;
        }
        out.putStringArray("gambar", g);
        out.putStringArray("nama", nm);
        out.putIntArray("pasang", ps);
        out.putBooleanArray("isGambar", ig);
        out.putIntArray("status", st);
        out.putInt("skor", skor);
        out.putInt("langkah", langkah);
        out.putInt("kombo", kombo);
        out.putLong("sisaMs", sisaMs);
        out.putBoolean("mulai", mulai);
        out.putBoolean("selesai", selesai);
        out.putBoolean("dariServer", dariServer);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        batalTimer();
        handler.removeCallbacksAndMessages(null);
        if (suara != null) {
            suara.release();
            suara = null;
        }
        // Kartu yang menggantung (dibalik tapi belum dinilai) dikembalikan menghadap bawah
        for (Kartu k : deck) {
            if (k.status == TERBUKA) k.status = TUTUP;
            k.tampilan = null;
        }
        terbuka.clear();
        terkunci = false;
    }

    // ===================== MEMUAT KARTU =====================

    private void muatSoal() {
        batalTimer();
        handler.removeCallbacksAndMessages(null);
        deck.clear();
        terbuka.clear();
        mulai = false;
        selesai = false;
        terkunci = false;
        progress.setVisibility(View.VISIBLE);
        grid.removeAllViews();
        tvInfo.setText("Menyiapkan kartu...");
        tvSumber.setText("");

        // Tabel sendiri (kartu_budaya), terpisah dari soal_kuis milik Kuis Gambar
        Api.get(requireContext(), "kartu_list.php", new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) throws JSONException {
                if (getView() == null) return;
                JSONArray arr = json.getJSONArray("data");
                List<String[]> mentah = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    mentah.add(new String[]{o.getString("gambar"), o.getString("nama")});
                }
                siapkan(mentah, true);
            }

            @Override public void onDitolak(String pesan) { pakaiBawaan(); }
            @Override public void onGagal(String pesan) { pakaiBawaan(); }
        });
    }

    private void pakaiBawaan() {
        if (getView() == null) return;
        List<String[]> mentah = new ArrayList<>();
        Collections.addAll(mentah, BAWAAN);
        siapkan(mentah, false);
    }

    // Saring soal yang gambarnya benar-benar ada di res/drawable dan namanya tidak kembar
    private void siapkan(List<String[]> mentah, boolean server) {
        progress.setVisibility(View.GONE);
        List<String[]> layak = new ArrayList<>();
        Set<String> sudah = new HashSet<>();
        for (String[] s : mentah) {
            int resId = getResources().getIdentifier(s[0], "drawable",
                    requireContext().getPackageName());
            if (resId != 0 && sudah.add(s[1].toLowerCase(Locale.ROOT))) layak.add(s);
        }
        if (layak.size() < 2) {
            tvInfo.setText("Kartu belum cukup. Butuh minimal 2 soal dengan gambar yang ada.");
            return;
        }
        sumberSemua = layak;
        dariServer = server;
        tvSumber.setText(server ? "Kartu dari server" : "Kartu bawaan (server tidak terhubung)");
        mulaiPermainan();
    }

    private void mainLagi() {
        if (sumberSemua != null && sumberSemua.size() >= 2) {
            mulaiPermainan();   // acak ulang dari soal yang sudah dimuat
        } else {
            muatSoal();         // setelah rotasi: muat ulang dulu
        }
    }

    private void mulaiPermainan() {
        List<String[]> acak = new ArrayList<>(sumberSemua);
        Collections.shuffle(acak);
        int jumlah = Math.min(MAKS_PASANG, acak.size());

        batalTimer();
        handler.removeCallbacksAndMessages(null);
        deck.clear();
        terbuka.clear();
        for (int i = 0; i < jumlah; i++) {
            String[] s = acak.get(i);
            deck.add(new Kartu(s[0], s[1], i, true));   // kartu foto
            deck.add(new Kartu(s[0], s[1], i, false));  // kartu nama
        }
        Collections.shuffle(deck);

        skor = 0;
        langkah = 0;
        kombo = 0;
        pasanganCocok = 0;
        sisaMs = jumlah * WAKTU_PER_PASANG_MS;
        mulai = false;
        selesai = false;
        terkunci = false;
        skorTerkirim = false;

        bangunGrid();
        tvInfo.setText("Ketuk kartu untuk membalik. Timer mulai di kartu pertama.");
        perbaruiStatus();
    }

    // ===================== TAMPILAN KARTU =====================

    private void bangunGrid() {
        grid.removeAllViews();
        grid.setColumnCount(KOLOM);
        for (Kartu k : deck) {
            View v = getLayoutInflater().inflate(R.layout.item_kartu_memori, grid, false);
            k.tampilan = v;

            if (k.isGambar) {
                int resId = getResources().getIdentifier(k.gambar, "drawable",
                        requireContext().getPackageName());
                ((ImageView) v.findViewById(R.id.ivGambarKartu)).setImageResource(resId);
            } else {
                ((TextView) v.findViewById(R.id.tvNamaKartu)).setText(k.nama);
            }
            v.setContentDescription(k.isGambar ? "Kartu foto" : "Kartu nama");

            // Kolom berbagi lebar sama rata (bobot 1), tinggi tetap
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.height = dp(92);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));

            terapkanSisi(k);
            v.setOnClickListener(x -> saatKartuDiketuk(k));
            grid.addView(v, lp);
        }
    }

    // Menampilkan sisi kartu sesuai status (tanpa animasi)
    private void terapkanSisi(Kartu k) {
        View v = k.tampilan;
        if (v == null) return;
        boolean tampak = k.status != TUTUP;
        v.findViewById(R.id.tvTutupKartu).setVisibility(tampak ? View.GONE : View.VISIBLE);
        v.findViewById(R.id.ivGambarKartu)
                .setVisibility(tampak && k.isGambar ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.tvNamaKartu)
                .setVisibility(tampak && !k.isGambar ? View.VISIBLE : View.GONE);
        int warna = k.status == COCOK ? Color.parseColor("#C8E6C9")
                : tampak ? Color.parseColor("#FFF3E0")
                : Color.parseColor("#8B4513");
        v.setBackground(bentuk(warna));
        if (k.status == COCOK) {
            v.setContentDescription("Pasangan cocok: " + k.nama);
        }
    }

    // Animasi balik kartu: menyempit sampai garis, ganti sisi, lalu melebar lagi
    private void animasiBalik(Kartu k) {
        View v = k.tampilan;
        if (v == null) return;
        v.animate().scaleX(0f).setDuration(110).withEndAction(() -> {
            terapkanSisi(k); // memakai status TERBARU saat animasi sampai di tengah
            v.animate().scaleX(1f).setDuration(110).start();
        }).start();
    }

    private GradientDrawable bentuk(int warna) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(warna);
        g.setCornerRadius(dp(10));
        return g;
    }

    private int dp(int nilai) {
        return Math.round(nilai * getResources().getDisplayMetrics().density);
    }

    // ===================== LOGIKA PERMAINAN =====================

    private void saatKartuDiketuk(Kartu k) {
        if (selesai || terkunci || k.status != TUTUP) return;
        if (!mulai) {
            mulai = true;
            mulaiTimer();
        }
        k.status = TERBUKA;
        terbuka.add(k);
        animasiBalik(k);

        if (terbuka.size() == 2) {
            langkah++;
            nilaiPasangan();
        }
        perbaruiStatus();
    }

    private void nilaiPasangan() {
        final Kartu a = terbuka.get(0);
        final Kartu b = terbuka.get(1);

        // Cocok kalau nomor pasangnya sama DAN satu foto, satu nama
        if (a.pasang == b.pasang && a.isGambar != b.isGambar) {
            a.status = COCOK;
            b.status = COCOK;
            terbuka.clear();
            kombo++;
            pasanganCocok++;
            int poin = 10 + 5 * (kombo - 1);
            skor += poin;
            tvInfo.setText("Cocok: " + a.nama + "! +" + poin
                    + (kombo > 1 ? " (kombo x" + kombo + ")" : ""));
            bunyi(R.raw.suara_benar);
            // warna hijau muncul setelah animasi balik selesai
            handler.postDelayed(() -> {
                terapkanSisi(a);
                terapkanSisi(b);
            }, 260);

            if (pasanganCocok == deck.size() / 2) {
                batalTimer();
                // sedikit jeda supaya pasangan terakhir sempat terlihat
                handler.postDelayed(() -> selesaiGame(true), 500);
            }
        } else {
            kombo = 0;
            skor = Math.max(0, skor - 2);
            terkunci = true; // cegah ketukan ketiga selama kartu salah masih terlihat
            tvInfo.setText("Belum cocok. Ingat posisinya!");
            bunyi(R.raw.suara_salah);
            handler.postDelayed(() -> {
                a.status = TUTUP;
                b.status = TUTUP;
                terbuka.clear();
                animasiBalik(a);
                animasiBalik(b);
                terkunci = false;
            }, JEDA_SALAH_MS);
        }
    }

    private void selesaiGame(boolean menang) {
        if (selesai || getView() == null) return;
        selesai = true;
        batalTimer();

        int bonus = 0;
        if (menang) {
            bonus = (int) (sisaMs / 1000);
            skor += bonus;
        }
        boolean rekorBaru = skor > highScore();
        if (rekorBaru) simpanHighScore(skor);
        perbaruiStatus();

        if (!skorTerkirim) kirimSkor();

        String judul = menang ? "Semua pasangan ditemukan!" : "Waktu habis";
        String pesan = "Skor: " + skor
                + (menang ? " (termasuk bonus waktu " + bonus + ")" : "")
                + "\nLangkah: " + langkah
                + "\nPasangan: " + pasanganCocok + " dari " + (deck.size() / 2)
                + (rekorBaru ? "\n\nSkor tertinggi baru!" : "\n\nSkor tertinggi: " + highScore());
        tvInfo.setText(judul);

        new AlertDialog.Builder(requireContext())
                .setTitle(judul)
                .setMessage(pesan)
                .setPositiveButton("Main Lagi", (d, w) -> mainLagi())
                .setNegativeButton("Tutup", null)
                .show();
    }

    // ===================== TIMER, SUARA, SKOR TERTINGGI =====================

    private void mulaiTimer() {
        batalTimer();
        timer = new CountDownTimer(sisaMs, 250) {
            @Override
            public void onTick(long sisa) {
                sisaMs = sisa;
                perbaruiWaktu();
            }

            @Override
            public void onFinish() {
                sisaMs = 0;
                perbaruiWaktu();
                selesaiGame(false);
            }
        }.start();
    }

    private void batalTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void bunyi(int resId) {
        try {
            if (suara != null) {
                suara.release();
                suara = null;
            }
            final MediaPlayer mp = MediaPlayer.create(requireContext(), resId);
            if (mp == null) return;
            mp.setOnCompletionListener(p -> {
                p.release();
                if (suara == p) suara = null;
            });
            suara = mp;
            mp.start();
        } catch (Exception ignored) {
            // suara hanya pelengkap; kegagalan memutar tidak boleh menghentikan game
        }
    }

    private SharedPreferences pref() {
        return requireContext().getSharedPreferences("pasangkan_budaya", Context.MODE_PRIVATE);
    }

    private int highScore() {
        return pref().getInt("high", 0);
    }

    private void simpanHighScore(int nilai) {
        pref().edit().putInt("high", nilai).apply();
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
            }
        });
    }

    // ===================== PEMBARUAN TEKS =====================

    private void perbaruiStatus() {
        if (getView() == null) return;
        tvSkor.setText("Skor: " + skor);
        tvLangkah.setText("Langkah: " + langkah);
        tvHigh.setText("Skor tertinggi: " + highScore());
        perbaruiWaktu();
    }

    private void perbaruiWaktu() {
        if (getView() == null) return;
        long detik = (sisaMs + 999) / 1000;
        tvWaktu.setText(String.format(Locale.US, "Waktu: %02d:%02d", detik / 60, detik % 60));
    }

}
