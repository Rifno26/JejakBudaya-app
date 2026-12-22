package com.example.jejakbudaya.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.Lokasi;

import java.util.List;
import java.util.Locale;

public class LokasiAdapter extends RecyclerView.Adapter<LokasiAdapter.VH> {

    public interface OnItemClick {
        void onClick(Lokasi lokasi);
    }

    private List<Lokasi> data;
    private final OnItemClick listener;

    public LokasiAdapter(List<Lokasi> data, OnItemClick listener) {
        this.data = data;
        this.listener = listener;
    }

    public void perbaruiDaftar(List<Lokasi> baru) {
        this.data = baru;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lokasi, parent, false);
        return new VH(v);
    }

    private int getFotoLokasiRes(String nama) {
        if (nama == null) {
            return R.drawable.ic_thumb_destinasi;
        }
        String key = nama.toLowerCase(Locale.ROOT);
        if (key.contains("ust") || key.contains("tamansiswa") || key.contains("kampus")) {
            return R.drawable.foto_kampus_ust;
        } else if (key.contains("keraton")) {
            return R.drawable.foto_keraton_yogyakarta;
        } else if (key.contains("taman sari") || key.contains("tamansari")) {
            return R.drawable.foto_taman_sari;
        } else if (key.contains("batik")) {
            return R.drawable.foto_batik;
        } else if (key.contains("gudeg")) {
            return R.drawable.foto_gudeg;
        }
        return R.drawable.ic_thumb_destinasi;
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Lokasi l = data.get(position);
        h.tvNama.setText(l.nama);
        h.tvJenis.setText(l.jenis);
        h.ivFotoLokasi.setImageResource(getFotoLokasiRes(l.nama));

        String jenis = l.jenis != null ? l.jenis.toUpperCase(Locale.ROOT) : "";
        if (jenis.contains("UMKM")) {
            h.tvJenis.setTextColor(android.graphics.Color.parseColor("#16A34A"));
        } else {
            h.tvJenis.setTextColor(android.graphics.Color.parseColor("#FF5E1E"));
        }
        h.itemView.setOnClickListener(v -> listener.onClick(l));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvNama, tvJenis;
        ImageView ivFotoLokasi;

        VH(View v) {
            super(v);
            tvNama = v.findViewById(R.id.tvNama);
            tvJenis = v.findViewById(R.id.tvJenis);
            ivFotoLokasi = v.findViewById(R.id.ivFotoLokasi);
        }
    }
}
