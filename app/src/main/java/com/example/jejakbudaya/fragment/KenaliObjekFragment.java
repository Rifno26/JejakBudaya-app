package com.example.jejakbudaya.fragment;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.R;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Kenali Objek (AI) dengan Google ML Kit Image Labeling (model bundled).
 * Model ikut di dalam aplikasi, jadi gambar diproses di perangkat dan
 * tidak dikirim ke server.
 */
public class KenaliObjekFragment extends Fragment {

    private Uri uriTerakhir;
    private float ambang = 0.60f;     // 0.0 sampai 1.0
    private File fotoBaru;            // berkas kamera yang sedang diambil
    private boolean sedangProses = false;
    private boolean perluUlang = false; // ambang diubah saat proses berjalan

    private ImageView ivGambar;
    private TextView tvHasil, tvWaktu, tvAmbang;
    private ProgressBar progress;
    private SeekBar seekAmbang;
    private Button btnGaleri, btnKamera, btnPengaturan;

    // Galeri: GetContent tidak memerlukan izin penyimpanan
    private final ActivityResultLauncher<String> galeriLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    pilihGambar(uri);
                } else {
                    Toast.makeText(requireContext(), "Pemilihan gambar dibatalkan",
                            Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Uri> kameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), berhasil -> {
                if (berhasil && fotoBaru != null && fotoBaru.length() > 0) {
                    Uri uri = FileProvider.getUriForFile(requireContext(),
                            requireContext().getPackageName() + ".fileprovider", fotoBaru);
                    pilihGambar(uri);
                } else {
                    if (fotoBaru != null) fotoBaru.delete();
                    fotoBaru = null;
                    Toast.makeText(requireContext(), "Pengambilan foto dibatalkan",
                            Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String> izinKameraLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), diberi -> {
                if (diberi) {
                    btnPengaturan.setVisibility(View.GONE);
                    bukaKamera();
                } else {
                    tvHasil.setText("Izin kamera ditolak. Anda masih bisa memilih gambar dari galeri.");
                    btnPengaturan.setVisibility(View.VISIBLE);
                }
            });

    public KenaliObjekFragment() {
        super(R.layout.fragment_kenali_objek);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            String u = savedInstanceState.getString("uri");
            if (u != null) uriTerakhir = Uri.parse(u);
            ambang = savedInstanceState.getFloat("ambang", 0.60f);
            String f = savedInstanceState.getString("fotoBaru");
            if (f != null) fotoBaru = new File(f);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        if (uriTerakhir != null) out.putString("uri", uriTerakhir.toString());
        out.putFloat("ambang", ambang);
        if (fotoBaru != null) out.putString("fotoBaru", fotoBaru.getAbsolutePath());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ivGambar = view.findViewById(R.id.ivGambarAi);
        tvHasil = view.findViewById(R.id.tvHasilAi);
        tvWaktu = view.findViewById(R.id.tvWaktuAi);
        tvAmbang = view.findViewById(R.id.tvAmbang);
        progress = view.findViewById(R.id.progressAi);
        seekAmbang = view.findViewById(R.id.seekAmbang);
        btnGaleri = view.findViewById(R.id.btnGaleri);
        btnKamera = view.findViewById(R.id.btnKameraAi);
        btnPengaturan = view.findViewById(R.id.btnPengaturanAi);

        btnGaleri.setOnClickListener(v -> galeriLauncher.launch("image/*"));
        btnKamera.setOnClickListener(v ->
                izinKameraLauncher.launch(Manifest.permission.CAMERA));
        btnPengaturan.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.fromParts("package", requireContext().getPackageName(), null));
            startActivity(i);
        });

        // Ambang confidence (0-100). Nilai label muncul langsung saat digeser,
        // tetapi analisis diulang setelah jari dilepas (bukan tiap gerakan kecil).
        int persen = Math.round(ambang * 100);
        seekAmbang.setProgress(persen);
        tvAmbang.setText("Ambang confidence: " + persen + "%");
        seekAmbang.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                ambang = p / 100f;
                tvAmbang.setText("Ambang confidence: " + p + "%");
            }

            @Override public void onStartTrackingTouch(SeekBar sb) { }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                if (uriTerakhir != null) analisis(uriTerakhir);
            }
        });

        // Setelah rotasi: tampilkan lagi gambar terakhir dan analisis ulang
        if (uriTerakhir != null && tampilkanGambar(uriTerakhir)) {
            analisis(uriTerakhir);
        }
    }

    private void bukaKamera() {
        File dir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (dir == null) {
            Toast.makeText(requireContext(), "Penyimpanan tidak tersedia",
                    Toast.LENGTH_LONG).show();
            return;
        }
        fotoBaru = new File(dir, "objek_" + System.currentTimeMillis() + ".jpg");
        Uri uri = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", fotoBaru);
        try {
            kameraLauncher.launch(uri);
        } catch (ActivityNotFoundException e) {
            fotoBaru = null;
            Toast.makeText(requireContext(), "Aplikasi kamera tidak tersedia",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void pilihGambar(Uri uri) {
        uriTerakhir = uri;
        if (tampilkanGambar(uri)) analisis(uri);
    }

    // ===================== MENAMPILKAN GAMBAR =====================

    // false kalau gambar tidak bisa dibaca (mis. berkas bukan gambar)
    private boolean tampilkanGambar(Uri uri) {
        Bitmap bmp = muatBitmap(uri, 1000);
        if (bmp == null) {
            ivGambar.setImageDrawable(null);
            tvHasil.setText("Gambar tidak dapat dibaca. Pilih berkas gambar yang lain.");
            tvWaktu.setText("");
            return false;
        }
        ivGambar.setImageBitmap(bmp);
        return true;
    }

    // Baca gambar yang sudah diperkecil agar hemat memori, lalu putar sesuai EXIF
    private Bitmap muatBitmap(Uri uri, int maksSisi) {
        ContentResolver cr = requireContext().getContentResolver();
        try {
            BitmapFactory.Options batas = new BitmapFactory.Options();
            batas.inJustDecodeBounds = true;
            try (InputStream in = cr.openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, batas);
            }
            int sisi = Math.max(batas.outWidth, batas.outHeight);
            if (sisi <= 0) return null;

            int sample = 1;
            while (sisi / (sample * 2) >= maksSisi) sample *= 2;
            BitmapFactory.Options opsi = new BitmapFactory.Options();
            opsi.inSampleSize = sample;

            Bitmap bmp;
            try (InputStream in = cr.openInputStream(uri)) {
                bmp = BitmapFactory.decodeStream(in, null, opsi);
            }
            if (bmp == null) return null;

            int derajat = 0;
            try (InputStream in = cr.openInputStream(uri)) {
                ExifInterface exif = new ExifInterface(in);
                switch (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL)) {
                    case ExifInterface.ORIENTATION_ROTATE_90: derajat = 90; break;
                    case ExifInterface.ORIENTATION_ROTATE_180: derajat = 180; break;
                    case ExifInterface.ORIENTATION_ROTATE_270: derajat = 270; break;
                    default: break;
                }
            } catch (Exception ignored) { }
            if (derajat != 0) {
                Matrix m = new Matrix();
                m.postRotate(derajat);
                bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
            }
            return bmp;
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }

    // ===================== ANALISIS ML KIT =====================

    private void analisis(Uri uri) {
        if (sedangProses) {            // ambang berubah saat proses: ulangi setelah selesai
            perluUlang = true;
            return;
        }
        sedangProses = true;
        aturTombol();
        progress.setVisibility(View.VISIBLE);
        tvHasil.setText("Memproses...");
        tvWaktu.setText("");
        final long mulai = SystemClock.elapsedRealtime();

        try {
            // STEP 1: siapkan gambar. STEP 2: opsi. STEP 3: labeler. STEP 4: proses.
            InputImage gambar = InputImage.fromFilePath(requireContext(), uri);
            ImageLabelerOptions opsi = new ImageLabelerOptions.Builder()
                    .setConfidenceThreshold(ambang)
                    .build();
            ImageLabeler labeler = ImageLabeling.getClient(opsi);

            labeler.process(gambar)
                    .addOnSuccessListener(labels -> {
                        if (getView() == null) return;
                        long waktuMs = SystemClock.elapsedRealtime() - mulai;
                        tampilkanHasil(labels, waktuMs);
                    })
                    .addOnFailureListener(e -> {
                        if (getView() == null) return;
                        tvHasil.setText("Gagal memproses gambar. Coba gambar lain.");
                    })
                    .addOnCompleteListener(t -> {
                        labeler.close();   // lepas resource
                        selesaiProses();
                    });
        } catch (IOException e) {
            tvHasil.setText("Gambar tidak dapat dibaca.");
            selesaiProses();
        }
    }

    private void selesaiProses() {
        sedangProses = false;
        if (getView() == null) return;
        progress.setVisibility(View.GONE);
        aturTombol();
        if (perluUlang && uriTerakhir != null) {
            perluUlang = false;
            analisis(uriTerakhir);
        }
        perluUlang = false;
    }

    private void aturTombol() {
        btnGaleri.setEnabled(!sedangProses);
        btnKamera.setEnabled(!sedangProses);
    }

    private void tampilkanHasil(List<ImageLabel> labels, long waktuMs) {
        if (labels.isEmpty()) {
            tvHasil.setText("Tidak ada label di atas ambang confidence "
                    + Math.round(ambang * 100) + "%. Coba turunkan ambangnya.");
        } else {
            List<ImageLabel> urut = new ArrayList<>(labels);
            Collections.sort(urut, (a, b) -> Float.compare(b.getConfidence(), a.getConfidence()));
            StringBuilder sb = new StringBuilder("Tiga label teratas:\n");
            for (int i = 0; i < Math.min(3, urut.size()); i++) {
                sb.append(i + 1).append(". ").append(urut.get(i).getText())
                        .append(String.format(Locale.US, " (%.1f%%)",
                                urut.get(i).getConfidence() * 100))
                        .append("\n");
            }
            tvHasil.setText(sb.toString());
        }
        tvWaktu.setText("Waktu inferensi: " + waktuMs + " ms");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        sedangProses = false;
    }
}
