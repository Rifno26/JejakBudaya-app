package com.example.jejakbudaya.fragment;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.DataContoh;
import com.example.jejakbudaya.model.Lokasi;
import com.example.jejakbudaya.network.LokasiRepository;
import com.example.jejakbudaya.util.JarakUtil;
import com.example.jejakbudaya.util.PetaUtil;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PetaFragment extends Fragment {

    private MapView mapView;
    private MyLocationNewOverlay myLocation;
    private TextView tvJarak;
    private AutoCompleteTextView etCariPeta;
    private final GeoPoint pusatArea = new GeoPoint(-7.80, 110.365);
    private final Map<Lokasi, Marker> mapMarker = new HashMap<>();
    private final List<Lokasi> daftarLokasiPeta = new ArrayList<>();

    private final ActivityResultLauncher<String> izinLokasiLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), diberi -> {
                if (diberi) {
                    aktifkanLokasiSaya();
                    tvJarak.setText("Mencari lokasi Anda...");
                } else {
                    tvJarak.setText("Izin lokasi ditolak. Peta tetap bisa dipakai, "
                            + "tetapi fitur lokasi dan jarak dimatikan.");
                    Toast.makeText(requireContext(), "Izin lokasi ditolak",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        PetaUtil.konfigurasi(requireContext()); // sebelum inflate
        return inflater.inflate(R.layout.fragment_peta, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mapView = view.findViewById(R.id.mapView);
        tvJarak = view.findViewById(R.id.tvJarak);
        etCariPeta = view.findViewById(R.id.etCariPeta);

        mapView.setTileSource(PetaUtil.sumberTile());
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(14.0);
        mapView.getController().setCenter(pusatArea);

        tambahMarker();
        siapkanPencarianPeta();

        view.findViewById(R.id.btnPusat).setOnClickListener(v -> {
            mapView.getController().setZoom(14.0);
            mapView.getController().animateTo(pusatArea);
        });
        view.findViewById(R.id.btnLokasiSaya).setOnClickListener(v -> tombolLokasiSaya());

        if (punyaIzinLokasi()) aktifkanLokasiSaya();
    }

    private void tambahMarker() {
        daftarLokasiPeta.clear();
        daftarLokasiPeta.addAll(LokasiRepository.getDaftar());

        for (Lokasi l : daftarLokasiPeta) {
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(l.latitude, l.longitude));
            marker.setTitle(l.nama);
            marker.setSnippet(l.deskripsi);
            marker.setRelatedObject(l);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setOnMarkerClickListener((m, mv) -> {
                tampilkanJarak((Lokasi) m.getRelatedObject());
                m.showInfoWindow();
                return true;
            });
            mapView.getOverlays().add(marker);
            mapMarker.put(l, marker);
        }
        mapView.invalidate();
    }

    private void siapkanPencarianPeta() {
        List<String> namaLokasi = new ArrayList<>();
        for (Lokasi l : daftarLokasiPeta) {
            if (l.nama != null) namaLokasi.add(l.nama);
        }

        ArrayAdapter<String> adapterPeta = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, namaLokasi);
        etCariPeta.setAdapter(adapterPeta);

        etCariPeta.setOnItemClickListener((parent, view, position, id) -> {
            String dipilih = (String) parent.getItemAtPosition(position);
            fokusKeLokasi(dipilih);
        });

        etCariPeta.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                fokusKeLokasi(etCariPeta.getText().toString());
                return true;
            }
            return false;
        });
    }

    private void fokusKeLokasi(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) return;
        String lower = kataKunci.toLowerCase().trim();

        for (Lokasi l : daftarLokasiPeta) {
            if (l.nama != null && l.nama.toLowerCase().contains(lower)) {
                GeoPoint pt = new GeoPoint(l.latitude, l.longitude);
                mapView.getController().setZoom(16.5);
                mapView.getController().animateTo(pt);

                Marker m = mapMarker.get(l);
                if (m != null) {
                    m.showInfoWindow();
                }
                tampilkanJarak(l);
                Toast.makeText(requireContext(), "Menampilkan: " + l.nama, Toast.LENGTH_SHORT).show();
                return;
            }
        }
        Toast.makeText(requireContext(), "Lokasi '" + kataKunci + "' tidak ditemukan", Toast.LENGTH_SHORT).show();
    }

    private boolean punyaIzinLokasi() {
        return ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void aktifkanLokasiSaya() {
        if (myLocation != null || mapView == null) return;
        myLocation = new MyLocationNewOverlay(
                new GpsMyLocationProvider(requireContext().getApplicationContext()), mapView);
        myLocation.enableMyLocation();
        mapView.getOverlays().add(myLocation);
        mapView.invalidate();
    }

    private void tombolLokasiSaya() {
        if (!punyaIzinLokasi()) {
            izinLokasiLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            return;
        }
        LocationManager lm = (LocationManager)
                requireContext().getSystemService(Context.LOCATION_SERVICE);
        if (!lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("GPS tidak aktif")
                    .setMessage("Aktifkan GPS untuk melihat lokasi Anda.")
                    .setPositiveButton("Buka Pengaturan", (d, w) ->
                            startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                    .setNegativeButton("Batal", null)
                    .show();
            return;
        }
        aktifkanLokasiSaya();
        GeoPoint posisi = myLocation.getMyLocation();
        if (posisi == null) {
            tvJarak.setText("Lokasi belum tersedia, tunggu sebentar lalu coba lagi.");
        } else {
            mapView.getController().animateTo(posisi);
        }
    }

    private void tampilkanJarak(Lokasi l) {
        GeoPoint posisi = (myLocation != null) ? myLocation.getMyLocation() : null;
        if (posisi == null) {
            tvJarak.setText(l.nama + ": jarak belum bisa dihitung "
                    + "(lokasi Anda belum tersedia).");
        } else {
            float meter = JarakUtil.hitungMeter(posisi.getLatitude(), posisi.getLongitude(),
                    l.latitude, l.longitude);
            tvJarak.setText("Jarak ke " + l.nama + ": " + JarakUtil.format(meter)
                    + " (garis lurus)");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
        if (myLocation != null) myLocation.enableMyLocation();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
        if (myLocation != null) myLocation.disableMyLocation();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mapView != null) mapView.onDetach();
        mapView = null;
        myLocation = null;
    }
}
