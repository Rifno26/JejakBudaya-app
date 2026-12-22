package com.example.jejakbudaya.fragment;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.MainActivity;
import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.Lokasi;
import com.example.jejakbudaya.util.JarakUtil;
import com.example.jejakbudaya.util.ProdukLoader;
import com.example.jejakbudaya.view.VideoViewKu;

import java.util.Locale;

public class DetailLokasiFragment extends Fragment {

    // Daftar media (res/raw). Urutan judul harus sama dengan urutan resource.
    private final int[] daftarAudio = {R.raw.cerita_keraton, R.raw.cerita_tamansari};
    private final String[] judulAudio = {"Cerita Keraton", "Cerita Taman Sari"};
    private final int[] daftarVideo = {R.raw.video_keraton, R.raw.video_tamansari};
    private final String[] judulVideo = {"Video Keraton", "Video Taman Sari"};

    private int idxAudio = 0, idxVideo = 0;
    private int posAudioPulih = 0, posVideoPulih = 0;

    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private SeekBar seekBar;
    private TextView tvJudulAudio, tvWaktuAudio, tvJudulVideo;
    private VideoViewKu videoView;

    // Pencarian lokasi satu kali untuk check-in
    private LocationManager lmPencarian;
    private LocationListener listenerSekali;

    private final ActivityResultLauncher<String> izinLokasiLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), diberi -> {
                if (diberi) {
                    mulaiCheckin();
                } else {
                    Toast.makeText(requireContext(),
                            "Izin lokasi diperlukan untuk check-in", Toast.LENGTH_LONG).show();
                }
            });

    public DetailLokasiFragment() {
        super(R.layout.fragment_detail_lokasi);
    }

    public static DetailLokasiFragment newInstance(Lokasi l) {
        Bundle b = new Bundle();
        b.putInt("id", l.id);
        b.putString("nama", l.nama);
        b.putString("jenis", l.jenis);
        b.putString("deskripsi", l.deskripsi);
        b.putDouble("lat", l.latitude);
        b.putDouble("lon", l.longitude);
        b.putInt("radius", l.radiusMeter);
        DetailLokasiFragment f = new DetailLokasiFragment();
        f.setArguments(b);
        return f;
    }

    private Lokasi lokasiDariArgumen() {
        Bundle b = requireArguments();
        return new Lokasi(b.getInt("id"), b.getString("nama"), b.getString("jenis"),
                b.getString("deskripsi"), b.getDouble("lat"), b.getDouble("lon"),
                b.getInt("radius"));
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) { // pulihkan setelah rotasi
            idxAudio = savedInstanceState.getInt("idxAudio");
            idxVideo = savedInstanceState.getInt("idxVideo");
            posAudioPulih = savedInstanceState.getInt("posAudio");
            posVideoPulih = savedInstanceState.getInt("posVideo");
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle b = requireArguments();

        ((TextView) view.findViewById(R.id.tvNamaDetail)).setText(b.getString("nama"));
        ((TextView) view.findViewById(R.id.tvJenisDetail)).setText(b.getString("jenis"));
        ((TextView) view.findViewById(R.id.tvDeskripsiDetail)).setText(b.getString("deskripsi"));
        ((TextView) view.findViewById(R.id.tvRadiusDetail))
                .setText("Radius check-in: " + b.getInt("radius") + " m");

        ImageView ivHero = view.findViewById(R.id.ivHeroDetail);
        if (ivHero != null) {
            Lokasi l = lokasiDariArgumen();
            String namaTampil = ((TextView) view.findViewById(R.id.tvNamaDetail))
                    .getText().toString().toLowerCase(java.util.Locale.ROOT);

            int resId;
            if (namaTampil.contains("ust") || namaTampil.contains("tamansiswa")) {
                resId = R.drawable.foto_kampus_ust;
            } else if (namaTampil.contains("keraton")) {
                resId = R.drawable.foto_keraton_yogyakarta;
            } else if (namaTampil.contains("taman sari") || namaTampil.contains("tamansari")) {
                resId = R.drawable.foto_taman_sari;
            } else if (namaTampil.contains("batik")) {
                resId = R.drawable.foto_batik;
            } else if (namaTampil.contains("gudeg")) {
                resId = R.drawable.foto_gudeg;
            } else {
                resId = l.getGambarResId(requireContext());
            }

            if (resId != 0) {
                ivHero.setImageResource(resId);
            }
        }
        ProdukLoader.muat(this, b.getInt("id"), b.getString("jenis"),
                view.findViewById(R.id.tvJudulProduk),
                view.findViewById(R.id.containerProduk));

        view.findViewById(R.id.btnCheckin).setOnClickListener(v -> mulaiCheckin());

        // ---------- Audio ----------
        tvJudulAudio = view.findViewById(R.id.tvJudulAudio);
        tvWaktuAudio = view.findViewById(R.id.tvWaktuAudio);
        seekBar = view.findViewById(R.id.seekBarAudio);

        Button btnPlay = view.findViewById(R.id.btnPlay);
        Button btnPause = view.findViewById(R.id.btnPause);
        Button btnStop = view.findViewById(R.id.btnStop);
        Button btnAudioBerikut = view.findViewById(R.id.btnAudioBerikut);

        btnPlay.setOnClickListener(v -> mainkanAudio());
        btnPause.setOnClickListener(v -> jedaAudio());
        btnStop.setOnClickListener(v -> hentikanAudio());
        btnAudioBerikut.setOnClickListener(v -> {
            idxAudio = (idxAudio + 1) % daftarAudio.length;
            siapkanAudio(0);
            mainkanAudio();
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    perbaruiLabelWaktu(progress);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) { }
            @Override public void onStopTrackingTouch(SeekBar sb) { }
        });

        siapkanAudio(posAudioPulih);
        posAudioPulih = 0;

        // ---------- Video ----------
        tvJudulVideo = view.findViewById(R.id.tvJudulVideo);
        videoView = view.findViewById(R.id.videoView);
        MediaController kontrol = new MediaController(requireContext());
        kontrol.setAnchorView(videoView);
        videoView.setMediaController(kontrol);
        videoView.setSaatMulai(this::jedaAudio); // video mulai -> audio dijeda

        view.findViewById(R.id.btnVideoBerikut).setOnClickListener(v -> {
            idxVideo = (idxVideo + 1) % daftarVideo.length;
            posVideoPulih = 0;
            siapkanVideo(true);
        });

        siapkanVideo(false);
    }

    // ===================== CHECK-IN (validasi radius, UC-22) =====================

    private void mulaiCheckin() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            izinLokasiLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            return;
        }
        LocationManager lm = (LocationManager)
                requireContext().getSystemService(Context.LOCATION_SERVICE);
        if (!lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("GPS tidak aktif")
                    .setMessage("Aktifkan GPS untuk check-in.")
                    .setPositiveButton("Buka Pengaturan", (d, w) ->
                            startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                    .setNegativeButton("Batal", null)
                    .show();
            return;
        }
        Location lokasiUser = lokasiTerakhir(lm);
        if (lokasiUser != null) {
            validasiRadius(lokasiUser);
        } else {
            cariLokasiSekali(lm);
        }
    }

    // Ambil lokasi terakhir yang diketahui dari GPS dan jaringan, pilih yang terbaru
    private Location lokasiTerakhir(LocationManager lm) {
        Location terbaik = null;
        try {
            String[] penyedia = {LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER};
            for (String p : penyedia) {
                if (!lm.isProviderEnabled(p)) continue;
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (terbaik == null || l.getTime() > terbaik.getTime())) {
                    terbaik = l;
                }
            }
        } catch (SecurityException e) {
            // izin hanya "perkiraan"; GPS butuh izin lokasi yang tepat
        }
        return terbaik;
    }

    // Kalau belum ada lokasi tersimpan, minta satu kali pembaruan dari GPS
    private void cariLokasiSekali(LocationManager lm) {
        Toast.makeText(requireContext(), "Mencari lokasi, mohon tunggu...",
                Toast.LENGTH_LONG).show();
        batalkanPencarian();
        lmPencarian = lm;
        listenerSekali = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location lokasi) {
                batalkanPencarian();
                if (isAdded()) validasiRadius(lokasi);
            }
            @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
            @Override public void onProviderEnabled(@NonNull String provider) { }
            @Override public void onProviderDisabled(@NonNull String provider) { }
        };
        try {
            lm.requestSingleUpdate(LocationManager.GPS_PROVIDER, listenerSekali,
                    Looper.getMainLooper());
        } catch (SecurityException e) {
            batalkanPencarian();
            Toast.makeText(requireContext(), "Izin lokasi belum diberikan",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void batalkanPencarian() {
        if (lmPencarian != null && listenerSekali != null) {
            lmPencarian.removeUpdates(listenerSekali);
        }
        lmPencarian = null;
        listenerSekali = null;
    }

    private void validasiRadius(Location lokasiUser) {
        Lokasi tujuan = lokasiDariArgumen();
        if (JarakUtil.dalamRadius(lokasiUser.getLatitude(), lokasiUser.getLongitude(), tujuan)) {
            ((MainActivity) requireActivity()).tampilkanFragment(
                    BuktiKunjunganFragment.newInstance(tujuan.id,
                            lokasiUser.getLatitude(), lokasiUser.getLongitude(), tujuan.nama));
        } else {
            float jarak = JarakUtil.hitungMeter(lokasiUser.getLatitude(),
                    lokasiUser.getLongitude(), tujuan.latitude, tujuan.longitude);
            new AlertDialog.Builder(requireContext())
                    .setTitle("Di luar radius check-in")
                    .setMessage("Jarak Anda " + JarakUtil.format(jarak) + " dari "
                            + tujuan.nama + ", melebihi radius " + tujuan.radiusMeter + " m.")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    // ===================== AUDIO =====================

    private void siapkanAudio(int posisiAwal) {
        handler.removeCallbacks(perbaruiSeekBar);
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        tvJudulAudio.setText(judulAudio[idxAudio]);

        mediaPlayer = MediaPlayer.create(requireContext(), daftarAudio[idxAudio]);
        if (mediaPlayer == null) {
            Toast.makeText(requireContext(), "Audio tidak dapat dimuat",
                    Toast.LENGTH_LONG).show();
            return;
        }
        seekBar.setMax(mediaPlayer.getDuration());
        seekBar.setProgress(posisiAwal);
        if (posisiAwal > 0) mediaPlayer.seekTo(posisiAwal);
        perbaruiLabelWaktu(posisiAwal);

        mediaPlayer.setOnCompletionListener(mp -> {
            handler.removeCallbacks(perbaruiSeekBar);
            seekBar.setProgress(0);
            perbaruiLabelWaktu(0);
        });
    }

    private void mainkanAudio() {
        if (mediaPlayer == null) return;
        if (videoView != null) videoView.pause(); // hanya satu media yang bersuara
        mediaPlayer.start();
        handler.removeCallbacks(perbaruiSeekBar);
        handler.post(perbaruiSeekBar);
    }

    private void jedaAudio() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) mediaPlayer.pause();
    }

    private void hentikanAudio() {
        siapkanAudio(0);
    }

    private final Runnable perbaruiSeekBar = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                int pos = mediaPlayer.getCurrentPosition();
                seekBar.setProgress(pos);
                perbaruiLabelWaktu(pos);
                handler.postDelayed(this, 500);
            }
        }
    };

    private void perbaruiLabelWaktu(int posMs) {
        int durasi = mediaPlayer != null ? mediaPlayer.getDuration() : 0;
        tvWaktuAudio.setText(formatWaktu(posMs) + " / " + formatWaktu(durasi));
    }

    private String formatWaktu(int ms) {
        int detik = ms / 1000;
        return String.format(Locale.US, "%02d:%02d", detik / 60, detik % 60);
    }

    // ===================== VIDEO =====================

    private void siapkanVideo(boolean langsungPutar) {
        tvJudulVideo.setText(judulVideo[idxVideo]);
        videoView.setOnPreparedListener(mp -> {
            if (posVideoPulih > 0) {
                videoView.seekTo(posVideoPulih);
                posVideoPulih = 0;
            } else {
                videoView.seekTo(1); // tampilkan bingkai pertama sebagai pratinjau
            }
            if (langsungPutar) videoView.start();
        });
        videoView.setOnErrorListener((mp, what, extra) -> {
            Toast.makeText(requireContext(), "Video tidak dapat diputar",
                    Toast.LENGTH_LONG).show();
            return true;
        });
        videoView.setVideoURI(Uri.parse("android.resource://"
                + requireContext().getPackageName() + "/" + daftarVideo[idxVideo]));
    }

    // ===================== LIFECYCLE =====================

    @Override
    public void onPause() {
        super.onPause();
        batalkanPencarian();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.pause();
            posAudioPulih = mediaPlayer.getCurrentPosition();
        }
        if (videoView != null) {
            int p = videoView.getCurrentPosition();
            if (p > 0) posVideoPulih = p;
            videoView.pause();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("idxAudio", idxAudio);
        outState.putInt("idxVideo", idxVideo);
        outState.putInt("posAudio", posAudioPulih);
        outState.putInt("posVideo", posVideoPulih);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        batalkanPencarian();
        handler.removeCallbacksAndMessages(null);
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (videoView != null) {
            videoView.stopPlayback();
            videoView = null;
        }
    }
}
