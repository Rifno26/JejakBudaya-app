package com.example.jejakbudaya.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.adapter.HasilKuisAdapter;
import com.example.jejakbudaya.model.HasilKuis;
import com.example.jejakbudaya.network.Api;
import com.example.jejakbudaya.network.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * UC-14: Melihat Skor dan Peringkat. Sesuai penyederhanaan di panduan ("peringkat
 * kuis cukup menampilkan skor sendiri"), layar ini hanya daftar riwayat skor milik
 * pengguna yang sedang login, dengan percobaan skor tertinggi ditandai.
 */
public class RiwayatKuisFragment extends Fragment {

    private final List<HasilKuis> daftar = new ArrayList<>();
    private HasilKuisAdapter adapter;
    private ProgressBar progress;
    private TextView tvKosong, tvError;
    private View layoutError;
    private SessionManager session;

    public RiwayatKuisFragment() {
        super(R.layout.fragment_riwayat_kuis);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());

        progress = view.findViewById(R.id.progressRiwayatKuis);
        tvKosong = view.findViewById(R.id.tvKosongRiwayatKuis);
        tvError = view.findViewById(R.id.tvErrorRiwayatKuis);
        layoutError = view.findViewById(R.id.layoutErrorRiwayatKuis);

        RecyclerView rv = view.findViewById(R.id.rvRiwayatKuis);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HasilKuisAdapter(daftar);
        rv.setAdapter(adapter);

        view.findViewById(R.id.btnCobaLagiRiwayatKuis).setOnClickListener(v -> muat());
        muat();
    }

    private void muat() {
        progress.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        tvKosong.setVisibility(View.GONE);

        Api.get(requireContext(), "hasil_kuis_list.php?id_pengguna=" + session.getId(),
                new Api.Callback() {
                    @Override
                    public void onSukses(JSONObject json) throws JSONException {
                        if (getView() == null) return;
                        JSONArray arr = json.getJSONArray("data");
                        List<HasilKuis> baru = new ArrayList<>();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            baru.add(new HasilKuis(o.getInt("id_hasil"), o.getInt("skor"),
                                    o.getString("waktu_selesai"), o.getBoolean("terbaik")));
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
}
