package com.example.jejakbudaya.adapter;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.Kunjungan;
import com.example.jejakbudaya.model.Lokasi;

import java.util.List;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.VH> {

    public interface Aksi {
        void ubah(Kunjungan k);   // item diketuk
        void hapus(Kunjungan k);  // tombol Hapus
    }

    private final List<Kunjungan> data;
    private final Aksi aksi;

    public RiwayatAdapter(List<Kunjungan> data, Aksi aksi) {
        this.data = data;
        this.aksi = aksi;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_riwayat, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Kunjungan k = data.get(position);
        h.tvLokasi.setText(k.namaLokasi);
        h.tvWaktu.setText(k.waktu);
        h.tvCatatan.setText(TextUtils.isEmpty(k.catatan) ? "(tanpa catatan)" : k.catatan);
        h.tvStatus.setText("Status: " + k.status);
        h.itemView.setOnClickListener(v -> aksi.ubah(k));
        h.btnHapus.setOnClickListener(v -> aksi.hapus(k));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvLokasi, tvWaktu, tvCatatan, tvStatus;
        Button btnHapus;

        VH(View v) {
            super(v);
            tvLokasi = v.findViewById(R.id.tvLokasiRiwayat);
            tvWaktu = v.findViewById(R.id.tvWaktuRiwayat);
            tvCatatan = v.findViewById(R.id.tvCatatanRiwayat);
            tvStatus = v.findViewById(R.id.tvStatusRiwayat);
            btnHapus = v.findViewById(R.id.btnHapusRiwayat);
        }
    }

    public static class LokasiAdapter extends RecyclerView.Adapter<LokasiAdapter.VH> {

        public interface OnItemClick {
            void onClick(Lokasi lokasi);
        }

        private final List<Lokasi> data;
        private final OnItemClick listener;

        public LokasiAdapter(List<Lokasi> data, OnItemClick listener) {
            this.data = data;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_lokasi, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {

            Lokasi l = data.get(position);
            h.tvNama.setText(l.nama);
            h.tvJenis.setText(l.jenis);
            h.itemView.setOnClickListener(v -> listener.onClick(l));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvNama, tvJenis;

            VH(View v) {
                super(v);
                tvNama = v.findViewById(R.id.tvNama);
                tvJenis = v.findViewById(R.id.tvJenis);
            }
        }
    }
}
