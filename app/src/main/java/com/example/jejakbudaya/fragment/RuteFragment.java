package com.example.jejakbudaya.fragment;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.DataContoh;
import com.example.jejakbudaya.model.Lokasi;
import com.example.jejakbudaya.model.PosisiRombongan;
import com.example.jejakbudaya.util.JarakUtil;
import com.example.jejakbudaya.util.PetaUtil;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RuteFragment extends Fragment {

    private MapView mapView;
    private TextView tvDaftar;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean berjalan = false;

    private Lokasi tujuan; // titik terakhir rute = tujuan rombongan
    private final List<PosisiRombongan> peserta = new ArrayList<>();
    private final Map<String, Marker> markerPeserta = new HashMap<>();

    // Peserta dengan GPS asli (kode C0 seperti di modul)
    private PosisiRombongan pesertaGps;
    private LocationManager locationManager;
    private boolean izinDitolak = false;

    private final ActivityResultLauncher<String> izinLokasiLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), diberi -> {
                if (diberi) {
                    izinDitolak = false;
                    mulaiGps();
                } else {
                    izinDitolak = true;
                    pesertaGps.status = "Izin lokasi ditolak";
                    Toast.makeText(requireContext(),
                            "Izin lokasi ditolak. Peserta GPS tidak aktif, simulasi tetap jalan.",
                            Toast.LENGTH_LONG).show();
                }
                perbaruiMarkerDanDaftar();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        PetaUtil.konfigurasi(requireContext()); // sebelum inflate
        return inflater.inflate(R.layout.fragment_rute, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mapView = view.findViewById(R.id.mapRute);
        tvDaftar = view.findViewById(R.id.tvDaftarRombongan);

        mapView.setTileSource(PetaUtil.sumberTile());
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(14.0);
        mapView.getController().setCenter(new GeoPoint(-7.805, 110.368));

        // Rute contoh: 3 titik pertama dari data (Keraton, Taman Sari, Toko Batik)
        List<Lokasi> semua = DataContoh.daftarLokasi();
        List<Lokasi> rute = new ArrayList<>(semua.subList(0, Math.min(3, semua.size())));
        tujuan = rute.get(rute.size() - 1);
        gambarRute(rute);

        peserta.clear();
        markerPeserta.clear();
        buatPeserta();
        perbaruiMarkerDanDaftar();

        view.findViewById(R.id.btnMulai).setOnClickListener(v -> mulai());
        view.findViewById(R.id.btnJeda).setOnClickListener(v -> jeda());
        view.findViewById(R.id.btnReset).setOnClickListener(v -> reset());
    }

    // ===================== RUTE =====================

    private void gambarRute(List<Lokasi> rute) {
        List<GeoPoint> titik = new ArrayList<>();
        for (Lokasi l : rute) titik.add(new GeoPoint(l.latitude, l.longitude));

        Polyline garis = new Polyline();
        garis.setPoints(titik);
        garis.getOutlinePaint().setColor(Color.parseColor("#8B4513"));
        garis.getOutlinePaint().setStrokeWidth(8f);
        mapView.getOverlays().add(garis);

        for (int i = 0; i < rute.size(); i++) { // beri nomor urut pada judul
            Lokasi l = rute.get(i);
            Marker m = new Marker(mapView);
            m.setPosition(new GeoPoint(l.latitude, l.longitude));
            m.setTitle((i + 1) + ". " + l.nama);
            m.setSnippet(l.deskripsi);
            m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            mapView.getOverlays().add(m);
        }
    }

    // ===================== PESERTA =====================

    private void buatPeserta() {
        double tLat = tujuan.latitude, tLon = tujuan.longitude;

        // 4 peserta simulasi: warna, status, dan interval berbeda; titik awal agak jauh
        peserta.add(new PosisiRombongan("P1", "Budi", "Berjalan", "SIMULASI",
                tLat - 0.0160, tLon - 0.0160, Color.RED, 1000));
        peserta.add(new PosisiRombongan("P2", "Sari", "Santai", "SIMULASI",
                tLat - 0.0110, tLon + 0.0140, Color.BLUE, 2500));
        peserta.add(new PosisiRombongan("P3", "Andi", "Tertinggal", "SIMULASI",
                tLat + 0.0140, tLon - 0.0160, Color.rgb(0, 140, 0), 1500));
        peserta.add(new PosisiRombongan("P4", "Rina", "Menuju titik", "SIMULASI",
                tLat - 0.0210, tLon + 0.0040, Color.MAGENTA, 2000));

        // Peserta GPS asli. Posisi NaN = belum ada sinyal.
        pesertaGps = new PosisiRombongan("C0", "Saya (GPS)", "Menunggu sinyal GPS", "GPS",
                Double.NaN, Double.NaN, Color.rgb(255, 140, 0), 0);
        peserta.add(pesertaGps);

        int px = Math.round(18 * getResources().getDisplayMetrics().density);
        for (PosisiRombongan p : peserta) {
            Marker m = new Marker(mapView);
            m.setIcon(ikonBulat(p.warnaMarker, px));
            m.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
            m.setTitle(p.kodePeserta + " (" + p.namaPeserta + ")");
            m.setSnippet("Sumber: " + p.sumberData);
            m.setEnabled(p.punyaPosisi()); // peserta GPS disembunyikan sampai ada sinyal
            mapView.getOverlays().add(m);
            markerPeserta.put(p.kodePeserta, m);
        }
    }

    private Drawable ikonBulat(int warna, int ukuranPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(warna);
        d.setStroke(4, Color.WHITE);
        d.setSize(ukuranPx, ukuranPx);
        return d;
    }

    // ===================== SIMULASI =====================

    private void mulai() {
        if (berjalan) return; // cegah Mulai ganda
        berjalan = true;
        for (PosisiRombongan p : peserta) jalankan(p);
    }

    private void jeda() {
        berjalan = false; // runnable berikutnya berhenti sendiri
    }

    private void reset() {
        berjalan = false;
        handler.removeCallbacksAndMessages(null);
        for (PosisiRombongan p : peserta) {
            if (p != pesertaGps) p.reset(); // peserta GPS ikut posisi asli
        }
        perbaruiMarkerDanDaftar();
    }

    private void jalankan(PosisiRombongan p) {
        if (p == pesertaGps || p.tiba) return; // GPS tidak disimulasikan
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!berjalan || mapView == null) return;
                // geser 10% jarak yang tersisa ke arah tujuan
                p.latitude += (tujuan.latitude - p.latitude) * 0.1;
                p.longitude += (tujuan.longitude - p.longitude) * 0.1;
                float sisa = JarakUtil.hitungMeter(p.latitude, p.longitude,
                        tujuan.latitude, tujuan.longitude);
                if (sisa < 10) { // anggap sudah tiba
                    p.tiba = true;
                    p.status = "Tiba";
                }
                perbaruiMarkerDanDaftar();
                if (!p.tiba) handler.postDelayed(this, p.intervalMs);
            }
        }, p.intervalMs);
    }

    // Perbarui marker, hitung jarak, urutkan dari yang terdekat, tampilkan daftar
    private void perbaruiMarkerDanDaftar() {
        if (mapView == null) return;

        for (PosisiRombongan p : peserta) {
            Marker m = markerPeserta.get(p.kodePeserta);
            if (p.punyaPosisi()) {
                p.jarakKeTujuan = JarakUtil.hitungMeter(p.latitude, p.longitude,
                        tujuan.latitude, tujuan.longitude);
                if (m != null) {
                    m.setPosition(new GeoPoint(p.latitude, p.longitude));
                    m.setEnabled(true);
                }
            } else {
                p.jarakKeTujuan = Float.MAX_VALUE; // belum ada posisi: urutan paling bawah
                if (m != null) m.setEnabled(false);
            }
        }

        List<PosisiRombongan> urut = new ArrayList<>(peserta);
        Collections.sort(urut, (a, b) -> Float.compare(a.jarakKeTujuan, b.jarakKeTujuan));

        StringBuilder sb = new StringBuilder();
        sb.append("Tujuan: ").append(tujuan.nama).append("\n\n");
        for (int i = 0; i < urut.size(); i++) {
            PosisiRombongan p = urut.get(i);
            String jarak = p.punyaPosisi() ? JarakUtil.format(p.jarakKeTujuan) : "-";
            sb.append(i + 1).append(". ").append(p.kodePeserta)
                    .append(" (").append(p.namaPeserta).append("), ")
                    .append(jarak).append(", ")
                    .append(p.sumberData).append(", ")
                    .append(p.status).append("\n");
        }
        tvDaftar.setText(sb.toString());
        mapView.invalidate();
    }

    // ===================== GPS ASLI (peserta C0) =====================

    private boolean punyaIzinLokasi() {
        return ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void mulaiGps() {
        if (pesertaGps == null) return;
        if (!punyaIzinLokasi()) {
            if (!izinDitolak) {
                izinLokasiLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            }
            return;
        }
        locationManager = (LocationManager)
                requireContext().getSystemService(Context.LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            pesertaGps.status = "GPS nonaktif";
            perbaruiMarkerDanDaftar();
            return;
        }
        try {
            // pembaruan tiap 3 detik atau 5 meter
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000, 5,
                    gpsListener, Looper.getMainLooper());
            if (!pesertaGps.punyaPosisi()) pesertaGps.status = "Menunggu sinyal GPS";
        } catch (SecurityException e) {
            pesertaGps.status = "Izin lokasi belum diberikan";
        }
        perbaruiMarkerDanDaftar();
    }

    private void hentikanGps() {
        if (locationManager != null) locationManager.removeUpdates(gpsListener);
    }

    private final LocationListener gpsListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location lokasi) {
            pesertaGps.latitude = lokasi.getLatitude();
            pesertaGps.longitude = lokasi.getLongitude();
            pesertaGps.sumberData = "GPS";
            pesertaGps.status = "Aktif";
            perbaruiMarkerDanDaftar();
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            pesertaGps.status = "GPS nonaktif";
            perbaruiMarkerDanDaftar();
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            pesertaGps.status = "Menunggu sinyal GPS";
            perbaruiMarkerDanDaftar();
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) { }
    };

    // ===================== LIFECYCLE =====================

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
        mulaiGps();
        if (berjalan) {
            for (PosisiRombongan p : peserta) jalankan(p); // lanjutkan simulasi
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacksAndMessages(null); // hentikan pembaruan saat ke background
        hentikanGps();
        if (mapView != null) mapView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
        hentikanGps();
        if (mapView != null) mapView.onDetach();
        mapView = null;
    }
}
