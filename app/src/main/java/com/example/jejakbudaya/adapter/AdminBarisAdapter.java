package com.example.jejakbudaya.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;

import java.util.List;

/**
 * Adapter umum untuk daftar tiga baris teks (judul, sub, deskripsi).
 * Dipakai bersama oleh Kelola Lokasi dan Kelola Soal Kuis, jadi cukup satu adapter.
 * Tipe data (T) dan cara menampilkannya ditentukan oleh pemakai lewat interface Teks.
 */
public class AdminBarisAdapter<T> extends RecyclerView.Adapter<AdminBarisAdapter.VH> {

    public interface Teks<T> {
        String judul(T item);
        String sub(T item);
        String deskripsi(T item);
    }

    public interface Klik<T> {
        void saatKlik(T item);
    }

    private final List<T> daftar;
    private final Teks<T> teks;
    private final Klik<T> klik;

    public AdminBarisAdapter(List<T> daftar, Teks<T> teks, Klik<T> klik) {
        this.daftar = daftar;
        this.teks = teks;
        this.klik = klik;
    }

    public static class VH extends RecyclerView.ViewHolder {
        final TextView tvJudul, tvSub, tvDeskripsi;

        VH(@NonNull View v) {
            super(v);
            tvJudul = v.findViewById(R.id.tvJudulBaris);
            tvSub = v.findViewById(R.id.tvSubBaris);
            tvDeskripsi = v.findViewById(R.id.tvDeskripsiBaris);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_baris, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        T item = daftar.get(position);
        h.tvJudul.setText(teks.judul(item));
        h.tvSub.setText(teks.sub(item));
        String d = teks.deskripsi(item);
        h.tvDeskripsi.setText(d);
        h.tvDeskripsi.setVisibility(d == null || d.isEmpty() ? View.GONE : View.VISIBLE);
        h.itemView.setOnClickListener(v -> klik.saatKlik(item));
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }
}
