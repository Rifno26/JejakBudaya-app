package com.example.jejakbudaya.fragment;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.MainActivity;
import com.example.jejakbudaya.R;
import com.example.jejakbudaya.network.Api;
import com.example.jejakbudaya.network.SessionManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BuktiKunjunganFragment extends Fragment {

    // Data check-in dikirim dari DetailLokasiFragment lewat arguments
    public static BuktiKunjunganFragment newInstance(int idLokasi, double latUser,
                                                     double lonUser, String namaLokasi) {
        Bundle b = new Bundle();
        b.putInt("idLokasi", idLokasi);
        b.putDouble("latUser", latUser);
        b.putDouble("lonUser", lonUser);
        b.putString("namaLokasi", namaLokasi);
        BuktiKunjunganFragment f = new BuktiKunjunganFragment();
        f.setArguments(b);
        return f;
    }

    private File fotoFile, fotoBaru;
    private AlertDialog dialogSukses; // dialog "Check-in berhasil"

    private ImageView ivPratinjau;
    private TextView tvInfo, tvStatusKirim;
    private EditText etCatatan;
    private ProgressBar progressKirim;
    private Button btnAmbil, btnUlang, btnHapus, btnKirim, btnPengaturan;

    private final Handler handlerUi = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<Uri> kameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), berhasil -> {
                if (berhasil && fotoBaru != null && fotoBaru.length() > 0) {
                    if (fotoFile != null) fotoFile.delete();
                    fotoFile = fotoBaru;
                    fotoBaru = null;
                    tampilkanPratinjau();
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
                    Toast.makeText(requireContext(), "Izin kamera ditolak",
                            Toast.LENGTH_LONG).show();
                    tvInfo.setText("Izin kamera diperlukan untuk foto bukti kunjungan. "
                            + "Aktifkan lewat Pengaturan.");
                    btnPengaturan.setVisibility(View.VISIBLE);
                }
            });

    public BuktiKunjunganFragment() {
        super(R.layout.fragment_bukti_kunjungan);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            String p = savedInstanceState.getString("fotoPath");
            String b = savedInstanceState.getString("fotoBaruPath");
            if (p != null) fotoFile = new File(p);
            if (b != null) fotoBaru = new File(b);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (fotoFile != null) outState.putString("fotoPath", fotoFile.getAbsolutePath());
        if (fotoBaru != null) outState.putString("fotoBaruPath", fotoBaru.getAbsolutePath());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ivPratinjau = view.findViewById(R.id.ivPratinjau);
        tvInfo = view.findViewById(R.id.tvInfoFoto);
        tvStatusKirim = view.findViewById(R.id.tvStatusKirim);
        etCatatan = view.findViewById(R.id.etCatatan);
        progressKirim = view.findViewById(R.id.progressKirim);
        btnAmbil = view.findViewById(R.id.btnAmbilFoto);
        btnUlang = view.findViewById(R.id.btnAmbilUlang);
        btnHapus = view.findViewById(R.id.btnHapusFoto);
        btnKirim = view.findViewById(R.id.btnKirimBukti);
        btnPengaturan = view.findViewById(R.id.btnPengaturan);

        ((TextView) view.findViewById(R.id.tvJudulBukti))
                .setText("Bukti Kunjungan: " + requireArguments().getString("namaLokasi"));

        btnAmbil.setOnClickListener(v -> mintaIzinLaluKamera());
        btnUlang.setOnClickListener(v -> mintaIzinLaluKamera());
        btnHapus.setOnClickListener(v -> konfirmasiHapus());
        btnKirim.setOnClickListener(v -> kirim());
        btnPengaturan.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.fromParts("package", requireContext().getPackageName(), null));
            startActivity(i);
        });

        if (fotoFile != null && fotoFile.exists()) {
            tampilkanPratinjau();
        } else {
            fotoFile = null;
            kosongkanTampilan();
        }

        // Check-in sudah berhasil sebelum layar diputar: tampilkan lagi dialognya
        if (requireArguments().getBoolean("sukses")) {
            tampilkanDialogSukses(null, requireArguments().getString("namaLokasi", ""),
                    requireArguments().getString("waktuSukses", ""));
        }
    }

    // ===================== TAMPILAN SUKSES =====================

    private void tampilkanDialogSukses(@Nullable Bitmap foto, String namaLokasi, String waktu) {
        View v = getLayoutInflater().inflate(R.layout.dialog_checkin_sukses, null);
        ((TextView) v.findViewById(R.id.tvLokasiSukses)).setText(namaLokasi);
        ((TextView) v.findViewById(R.id.tvWaktuSukses)).setText(waktu);
        ImageView iv = v.findViewById(R.id.ivFotoSukses);
        if (foto != null) {
            iv.setImageBitmap(foto);
        } else {
            iv.setVisibility(View.GONE); // setelah rotasi, foto lokal sudah dihapus
        }

        dialogSukses = new AlertDialog.Builder(requireContext())
                .setView(v)
                .setCancelable(false) // pengguna harus memilih langkah berikutnya
                .setPositiveButton("Main Kuis", (d, w) -> selesaiLalu(new KuisFragment()))
                .setNeutralButton("Lihat Riwayat", (d, w) -> selesaiLalu(new RiwayatFragment()))
                .setNegativeButton("Selesai", (d, w) -> selesaiLalu(null))
                .show();
    }

    // Tutup layar bukti (kembali ke detail lokasi), lalu buka layar tujuan kalau ada
    private void selesaiLalu(@Nullable Fragment tujuan) {
        requireActivity().getSupportFragmentManager().popBackStack();
        if (tujuan != null) {
            ((MainActivity) requireActivity()).tampilkanFragment(tujuan);
        }
    }

    // ===================== KAMERA (Tahap 2) =====================

    private void mintaIzinLaluKamera() {
        izinKameraLauncher.launch(Manifest.permission.CAMERA);
    }

    private void bukaKamera() {
        File dir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (dir == null) {
            Toast.makeText(requireContext(), "Penyimpanan tidak tersedia",
                    Toast.LENGTH_LONG).show();
            return;
        }
        fotoBaru = new File(dir, "checkin_" + System.currentTimeMillis() + ".jpg");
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

    // Baca foto dengan ukuran diperkecil lalu putar sesuai data EXIF
    // (kamera sering menyimpan foto "miring" beserta catatan rotasinya)
    private Bitmap dekodeBitmap(String path, int sampleSize) {
        BitmapFactory.Options opsi = new BitmapFactory.Options();
        opsi.inSampleSize = sampleSize;
        Bitmap bmp = BitmapFactory.decodeFile(path, opsi);
        if (bmp == null) return null;

        int derajat = 0;
        try {
            ExifInterface exif = new ExifInterface(path);
            switch (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL)) {
                case ExifInterface.ORIENTATION_ROTATE_90: derajat = 90; break;
                case ExifInterface.ORIENTATION_ROTATE_180: derajat = 180; break;
                case ExifInterface.ORIENTATION_ROTATE_270: derajat = 270; break;
                default: break;
            }
        } catch (IOException ignored) { }
        if (derajat != 0) {
            Matrix m = new Matrix();
            m.postRotate(derajat);
            bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
        }
        return bmp;
    }

    private void tampilkanPratinjau() {
        Bitmap bmp = dekodeBitmap(fotoFile.getAbsolutePath(), 4);
        if (bmp == null) {
            tvInfo.setText("Foto tidak dapat dibaca. Silakan ambil ulang.");
            return;
        }
        ivPratinjau.setImageBitmap(bmp);

        String waktu = new SimpleDateFormat("dd MMM yyyy HH:mm:ss", new Locale("id", "ID"))
                .format(new Date(fotoFile.lastModified()));
        tvInfo.setText("Berkas: " + fotoFile.getName() + "\nWaktu: " + waktu
                + "\nUkuran: " + (fotoFile.length() / 1024) + " KB");

        btnAmbil.setVisibility(View.GONE);
        btnUlang.setVisibility(View.VISIBLE);
        btnHapus.setVisibility(View.VISIBLE);
    }

    private void kosongkanTampilan() {
        ivPratinjau.setImageDrawable(null);
        tvInfo.setText("Belum ada foto. Ambil foto sebagai bukti kunjungan.");
        btnAmbil.setVisibility(View.VISIBLE);
        btnUlang.setVisibility(View.GONE);
        btnHapus.setVisibility(View.GONE);
    }

    private void konfirmasiHapus() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus foto?")
                .setMessage("Foto bukti kunjungan akan dihapus.")
                .setPositiveButton("Ya", (d, w) -> {
                    if (fotoFile != null) fotoFile.delete();
                    fotoFile = null;
                    kosongkanTampilan();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // ===================== KIRIM KE SERVER (Tahap 6, bagian E) =====================

    private void kirim() {
        if (fotoFile == null) {
            Toast.makeText(requireContext(), "Ambil foto dulu", Toast.LENGTH_SHORT).show();
            return;
        }
        String catatan = etCatatan.getText().toString().trim();
        if (catatan.length() > 200) {
            etCatatan.setError("Maksimal 200 karakter");
            return;
        }

        aturKirim(true, null);
        final File berkas = fotoFile;

        // Mengecilkan foto cukup berat, jadi dikerjakan di thread terpisah
        new Thread(() -> {
            String base64 = fotoKeBase64(berkas);
            handlerUi.post(() -> {
                if (getView() == null) return;
                if (base64 == null) {
                    aturKirim(false, "Foto tidak dapat diproses. Coba ambil ulang.");
                } else {
                    kirimKeServer(base64, catatan);
                }
            });
        }).start();
    }

    // Perkecil (maks. 1280 px) lalu JPEG kualitas 80, target di bawah 1 MB (NFR-02)
    private String fotoKeBase64(File f) {
        try {
            Bitmap asli = dekodeBitmap(f.getAbsolutePath(), 2);
            if (asli == null) return null;
            float skala = Math.min(1f, 1280f / Math.max(asli.getWidth(), asli.getHeight()));
            Bitmap kecil = Bitmap.createScaledBitmap(asli,
                    Math.round(asli.getWidth() * skala),
                    Math.round(asli.getHeight() * skala), true);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            kecil.compress(Bitmap.CompressFormat.JPEG, 80, out);
            return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } catch (OutOfMemoryError e) {
            return null;
        }
    }

    private void kirimKeServer(String base64, String catatan) {
        Bundle arg = requireArguments();
        Map<String, String> p = new HashMap<>();
        p.put("id_pengguna", String.valueOf(new SessionManager(requireContext()).getId()));
        p.put("id_lokasi", String.valueOf(arg.getInt("idLokasi")));
        p.put("latitude", String.valueOf(arg.getDouble("latUser")));
        p.put("longitude", String.valueOf(arg.getDouble("lonUser")));
        p.put("catatan", catatan);
        p.put("foto", base64);

        // Timeout 20 detik; tanpa retry otomatis supaya check-in tidak terkirim dua kali
        Api.post(requireContext(), "checkin_kirim.php", p, 20000, new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) {
                if (getView() == null) return;
                // Ambil gambar kecil untuk ditampilkan SEBELUM berkas lokal dihapus
                Bitmap kecil = (fotoFile != null) ? dekodeBitmap(fotoFile.getAbsolutePath(), 4) : null;
                String namaLokasi = requireArguments().getString("namaLokasi", "");
                String waktu = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"))
                        .format(new Date());

                if (fotoFile != null) fotoFile.delete(); // salinan sudah ada di server
                fotoFile = null;

                // Dicatat di arguments (bertahan saat layar diputar) supaya dialog bisa
                // muncul lagi dan form kosong tidak dikira belum check-in
                requireArguments().putBoolean("sukses", true);
                requireArguments().putString("waktuSukses", waktu);
                tampilkanDialogSukses(kecil, namaLokasi, waktu);
            }

            @Override
            public void onDitolak(String pesan) {
                if (getView() == null) return;
                aturKirim(false, pesan); // mis. "Anda sudah check-in di lokasi ini hari ini"
            }

            @Override
            public void onGagal(String pesan) {
                if (getView() == null) return;
                // Berkas foto lokal tetap ada, jadi bisa dikirim ulang
                aturKirim(false, pesan + " Foto tetap tersimpan. Tekan Kirim Ulang.");
            }
        });
    }

    private void aturKirim(boolean mengirim, @Nullable String pesan) {
        progressKirim.setVisibility(mengirim ? View.VISIBLE : View.GONE);
        btnKirim.setEnabled(!mengirim);
        btnAmbil.setEnabled(!mengirim);
        btnUlang.setEnabled(!mengirim);
        btnHapus.setEnabled(!mengirim);
        if (mengirim) {
            tvStatusKirim.setText("Mengirim check-in...");
            tvStatusKirim.setVisibility(View.VISIBLE);
        } else if (pesan != null) {
            tvStatusKirim.setText(pesan);
            tvStatusKirim.setVisibility(View.VISIBLE);
            btnKirim.setText("Kirim Ulang");
        } else {
            tvStatusKirim.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dialogSukses != null && dialogSukses.isShowing()) dialogSukses.dismiss();
        dialogSukses = null;
        handlerUi.removeCallbacksAndMessages(null);
    }
}
