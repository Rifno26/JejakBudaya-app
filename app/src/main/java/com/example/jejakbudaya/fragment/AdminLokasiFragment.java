package com.example.jejakbudaya.fragment;

import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.adapter.AdminBarisAdapter;
import com.example.jejakbudaya.model.LokasiAdmin;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Kelola Lokasi (UC-16, UC-17): tambah, ubah, hapus destinasi dan UMKM. */
public class AdminLokasiFragment extends AdminDaftarFragment<LokasiAdmin> {

    @Override protected String judul() { return "Kelola Lokasi"; }
    @Override protected String petunjuk() { return "Ketuk item untuk mengubah atau menghapus"; }
    @Override protected String pesanKosong() { return "Belum ada lokasi. Tekan Tambah Lokasi."; }
    @Override protected String labelTambah() { return "Tambah Lokasi"; }
    @Override protected String endpointDaftar() { return "lokasi_list.php"; }

    @Override
    protected LokasiAdmin dariJson(JSONObject o) throws JSONException {
        return new LokasiAdmin(o.getInt("id_lokasi"), o.getString("nama"),
                o.getString("jenis"), teks(o, "deskripsi"), teks(o, "alamat"),
                o.getDouble("latitude"), o.getDouble("longitude"), o.getInt("radius_checkin"));
    }

    @Override
    protected RecyclerView.Adapter<?> buatAdapter() {
        return new AdminBarisAdapter<>(daftar, new AdminBarisAdapter.Teks<LokasiAdmin>() {
            @Override public String judul(LokasiAdmin l) { return l.nama; }
            @Override public String sub(LokasiAdmin l) {
                return l.jenis + " - radius " + l.radius + " m";
            }
            @Override public String deskripsi(LokasiAdmin l) { return l.alamat; }
        }, this::menuItem);
    }

    @Override
    protected void saatTambah() {
        formLokasi(null);
    }

    private void menuItem(LokasiAdmin l) {
        new AlertDialog.Builder(requireContext())
                .setTitle(l.nama)
                .setItems(new String[]{"Ubah", "Hapus"}, (d, which) -> {
                    if (which == 0) {
                        formLokasi(l);
                    } else {
                        konfirmasi("Hapus lokasi?",
                                "\"" + l.nama + "\" akan dihapus. Produk UMKM di lokasi ini "
                                        + "ikut terhapus.",
                                "Hapus", () -> {
                                    Map<String, String> p = new HashMap<>();
                                    p.put("id_lokasi", String.valueOf(l.id));
                                    kirim("lokasi_hapus.php", p, null);
                                });
                    }
                })
                .show();
    }

    // lama == null: mode tambah. Selain itu: mode ubah (form diisi data lama).
    private void formLokasi(@Nullable LokasiAdmin lama) {
        View v = getLayoutInflater().inflate(R.layout.dialog_admin_lokasi, null);
        EditText etNama = v.findViewById(R.id.etNamaLokasi);
        RadioGroup rgJenis = v.findViewById(R.id.rgJenis);
        RadioButton rbDestinasi = v.findViewById(R.id.rbDestinasi);
        RadioButton rbUmkm = v.findViewById(R.id.rbUmkm);
        EditText etDeskripsi = v.findViewById(R.id.etDeskripsiLokasi);
        EditText etAlamat = v.findViewById(R.id.etAlamatLokasi);
        EditText etLat = v.findViewById(R.id.etLatitude);
        EditText etLon = v.findViewById(R.id.etLongitude);
        EditText etRadius = v.findViewById(R.id.etRadius);

        if (lama == null) {
            rbDestinasi.setChecked(true);
            etRadius.setText("100");
        } else {
            etNama.setText(lama.nama);
            if ("UMKM".equals(lama.jenis)) rbUmkm.setChecked(true);
            else rbDestinasi.setChecked(true);
            etDeskripsi.setText(lama.deskripsi);
            etAlamat.setText(lama.alamat);
            etLat.setText(String.format(Locale.US, "%.6f", lama.latitude));
            etLon.setText(String.format(Locale.US, "%.6f", lama.longitude));
            etRadius.setText(String.valueOf(lama.radius));
        }

        AlertDialog d = new AlertDialog.Builder(requireContext())
                .setTitle(lama == null ? "Tambah Lokasi" : "Ubah Lokasi")
                .setView(v)
                .setPositiveButton("Simpan", null)   // diatur di bawah agar form tidak menutup
                .setNegativeButton("Batal", null)    // sendiri saat isian belum valid
                .create();

        d.setOnShowListener(x -> d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            // ---------- validasi di Android sebelum memanggil server ----------
            String nama = etNama.getText().toString().trim();
            if (nama.isEmpty()) {
                etNama.setError("Nama wajib diisi");
                return;
            }
            double lat, lon;
            int radius;
            try {
                lat = Double.parseDouble(etLat.getText().toString().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                etLat.setError("Isi dengan angka, mis. -7.8053");
                return;
            }
            if (lat < -90 || lat > 90) {
                etLat.setError("Latitude harus antara -90 dan 90");
                return;
            }
            try {
                lon = Double.parseDouble(etLon.getText().toString().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                etLon.setError("Isi dengan angka, mis. 110.3642");
                return;
            }
            if (lon < -180 || lon > 180) {
                etLon.setError("Longitude harus antara -180 dan 180");
                return;
            }
            try {
                radius = Integer.parseInt(etRadius.getText().toString().trim());
            } catch (NumberFormatException e) {
                etRadius.setError("Isi dengan angka bulat");
                return;
            }
            if (radius < 10) {
                etRadius.setError("Radius minimal 10 meter");
                return;
            }

            Map<String, String> p = new HashMap<>();
            p.put("nama", nama);
            p.put("jenis", rgJenis.getCheckedRadioButtonId() == R.id.rbUmkm ? "UMKM" : "DESTINASI");
            p.put("deskripsi", etDeskripsi.getText().toString().trim());
            p.put("alamat", etAlamat.getText().toString().trim());
            p.put("latitude", String.valueOf(lat));
            p.put("longitude", String.valueOf(lon));
            p.put("radius_checkin", String.valueOf(radius));
            if (lama == null) {
                kirim("lokasi_tambah.php", p, d);
            } else {
                p.put("id_lokasi", String.valueOf(lama.id));
                kirim("lokasi_ubah.php", p, d);
            }
        }));
        tampilkanForm(d);
    }
}
