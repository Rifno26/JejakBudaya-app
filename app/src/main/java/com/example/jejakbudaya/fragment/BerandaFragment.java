package com.example.jejakbudaya.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.MainActivity;
import com.example.jejakbudaya.R;
import com.example.jejakbudaya.adapter.LokasiAdapter;
import com.example.jejakbudaya.model.Lokasi;
import com.example.jejakbudaya.network.LokasiRepository;

import java.util.ArrayList;
import java.util.List;

public class BerandaFragment extends Fragment {

    private final List<Lokasi> daftar = new ArrayList<>();
    private LokasiAdapter adapter;
    private ProgressBar progress;
    private TextView tvKosong, tvError;
    private View layoutError;
    private EditText etCariLokasi;

    public BerandaFragment() {
        super(R.layout.fragment_beranda);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        progress = view.findViewById(R.id.progress);
        tvKosong = view.findViewById(R.id.tvKosong);
        tvError = view.findViewById(R.id.tvError);
        layoutError = view.findViewById(R.id.layoutError);
        etCariLokasi = view.findViewById(R.id.etCariLokasi);

        RecyclerView rv = view.findViewById(R.id.rvLokasi);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LokasiAdapter(new ArrayList<>(daftar), lokasi ->
                ((MainActivity) requireActivity())
                        .tampilkanFragment(DetailLokasiFragment.newInstance(lokasi)));
        rv.setAdapter(adapter);

        etCariLokasi.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDaftar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        view.findViewById(R.id.btnCobaLagi).setOnClickListener(v -> muatLokasi());
        muatLokasi();
        Button btnPasangkan = view.findViewById(R.id.btnPasangkan);
        btnPasangkan.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, new PasangkanBudayaFragment())
                    .addToBackStack(null)
                    .commit();
        });
        view.findViewById(R.id.btnKenaliObjek).setOnClickListener(v ->
                ((MainActivity) requireActivity()).tampilkanFragment(new KenaliObjekFragment()));
        view.findViewById(R.id.btnRiwayatKuis).setOnClickListener(v ->
                ((MainActivity) requireActivity()).tampilkanFragment(new RiwayatKuisFragment()));
    }

    private void filterDaftar(String query) {
        if (daftar.isEmpty()) return;

        List<Lokasi> tersaring = new ArrayList<>();
        String kueriLower = query.toLowerCase().trim();

        for (Lokasi l : daftar) {
            String nama = l.nama != null ? l.nama.toLowerCase() : "";
            String jenis = l.jenis != null ? l.jenis.toLowerCase() : "";
            String deskripsi = l.deskripsi != null ? l.deskripsi.toLowerCase() : "";

            if (nama.contains(kueriLower) || jenis.contains(kueriLower) || deskripsi.contains(kueriLower)) {
                tersaring.add(l);
            }
        }

        adapter.perbaruiDaftar(tersaring);

        if (tersaring.isEmpty()) {
            tvKosong.setText("Tidak ada lokasi yang cocok dengan '" + query + "'");
            tvKosong.setVisibility(View.VISIBLE);
        } else {
            tvKosong.setText("Belum ada data lokasi.");
            tvKosong.setVisibility(View.GONE);
        }
    }

    // Empat keadaan: loading, kosong, gagal, sukses
    private void muatLokasi() {
        progress.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        tvKosong.setVisibility(View.GONE);

        LokasiRepository.muat(requireContext(), new LokasiRepository.Callback() {
            @Override
            public void onSukses(List<Lokasi> hasil) {
                if (getView() == null) return; // layar sudah ditinggalkan
                progress.setVisibility(View.GONE);
                daftar.clear();
                daftar.addAll(hasil);
                filterDaftar(etCariLokasi.getText().toString());
            }

            @Override
            public void onGagal(String pesan) {
                if (getView() == null) return;
                progress.setVisibility(View.GONE);
                tvError.setText(pesan);
                layoutError.setVisibility(View.VISIBLE);
            }
        });
    }
}
