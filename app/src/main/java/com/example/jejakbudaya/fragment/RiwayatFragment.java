package com.example.jejakbudaya.fragment;

import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.adapter.RiwayatAdapter;
import com.example.jejakbudaya.model.Kunjungan;
import com.example.jejakbudaya.network.Api;
import com.example.jejakbudaya.network.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RiwayatFragment extends Fragment {

    private final List<Kunjungan> daftar = new ArrayList<>();
    private RiwayatAdapter adapter;
    private ProgressBar progress;
    private TextView tvKosong, tvError;
    private View layoutError;
    private SessionManager session;

    public RiwayatFragment() {
        super(R.layout.fragment_riwayat);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());

        progress = view.findViewById(R.id.progressRiwayat);
        tvKosong = view.findViewById(R.id.tvKosongRiwayat);
        tvError = view.findViewById(R.id.tvErrorRiwayat);
        layoutError = view.findViewById(R.id.layoutErrorRiwayat);

        RecyclerView rv = view.findViewById(R.id.rvRiwayat);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RiwayatAdapter(daftar, new RiwayatAdapter.Aksi() {
            @Override public void ubah(Kunjungan k) { dialogUbah(k); }
            @Override public void hapus(Kunjungan k) { dialogHapus(k); }
        });
        rv.setAdapter(adapter);

        view.findViewById(R.id.btnCobaLagiRiwayat).setOnClickListener(v -> muat());
        muat();
    }

    private void muat() {
        progress.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        tvKosong.setVisibility(View.GONE);

        Api.get(requireContext(), "riwayat_list.php?id_pengguna=" + session.getId(),
                new Api.Callback() {
                    @Override
                    public void onSukses(JSONObject json) throws JSONException {
                        if (getView() == null) return;
                        JSONArray arr = json.getJSONArray("data");
                        List<Kunjungan> baru = new ArrayList<>();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            baru.add(new Kunjungan(
                                    o.getInt("id_kunjungan"),
                                    o.getInt("id_lokasi"),
                                    o.getString("nama_lokasi"),
                                    o.getString("waktu_checkin"),
                                    o.isNull("catatan") ? "" : o.getString("catatan"),
                                    o.isNull("foto_url") ? "" : o.getString("foto_url"),
                                    o.getString("status_verifikasi"),
                                    o.getInt("poin_diperoleh")));
                        }
                        progress.setVisibility(View.GONE);
                        daftar.clear();
                        daftar.addAll(baru);
                        adapter.notifyDataSetChanged();
                        tvKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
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

    // ---------- Ubah catatan ----------
    private void dialogUbah(Kunjungan k) {
        EditText et = new EditText(requireContext());
        et.setHint("Catatan (maks. 200 karakter)");
        et.setText(k.catatan);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(200)});

        FrameLayout wadah = new FrameLayout(requireContext());
        int pad = Math.round(20 * getResources().getDisplayMetrics().density);
        wadah.setPadding(pad, pad / 2, pad, 0);
        wadah.addView(et);

        new AlertDialog.Builder(requireContext())
                .setTitle("Ubah catatan: " + k.namaLokasi)
                .setView(wadah)
                .setPositiveButton("Simpan", (d, w) -> {
                    String catatan = et.getText().toString().trim();
                    if (catatan.length() > 200) {
                        Toast.makeText(requireContext(), "Catatan maksimal 200 karakter",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    kirimUbah(k, catatan);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void kirimUbah(Kunjungan k, String catatan) {
        Map<String, String> p = new HashMap<>();
        p.put("id_kunjungan", String.valueOf(k.id));
        p.put("id_pengguna", String.valueOf(session.getId()));
        p.put("catatan", catatan);
        Api.post(requireContext(), "riwayat_ubah.php", p, 10000, hasilAksi());
    }

    // ---------- Hapus ----------
    private void dialogHapus(Kunjungan k) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus kunjungan?")
                .setMessage("Kunjungan ke " + k.namaLokasi + " beserta fotonya akan dihapus.")
                .setPositiveButton("Ya", (d, w) -> {
                    Map<String, String> p = new HashMap<>();
                    p.put("id_kunjungan", String.valueOf(k.id));
                    p.put("id_pengguna", String.valueOf(session.getId()));
                    Api.post(requireContext(), "riwayat_hapus.php", p, 10000, hasilAksi());
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // Callback bersama untuk ubah dan hapus: tampilkan pesan lalu muat ulang daftar
    private Api.Callback hasilAksi() {
        return new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) {
                if (getView() == null) return;
                Toast.makeText(requireContext(), json.optString("message"),
                        Toast.LENGTH_SHORT).show();
                muat();
            }

            @Override
            public void onDitolak(String pesan) {
                if (getView() == null) return;
                Toast.makeText(requireContext(), pesan, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onGagal(String pesan) {
                if (getView() == null) return;
                Toast.makeText(requireContext(), pesan, Toast.LENGTH_LONG).show();
            }
        };
    }
}
