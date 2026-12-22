package com.example.jejakbudaya.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.HasilKuis;

import java.util.List;

/** Daftar riwayat skor kuis, skor tertinggi diberi tanda "Skor Tertinggi". */
public class HasilKuisAdapter extends RecyclerView.Adapter<HasilKuisAdapter.VH> {

    private final List<HasilKuis> daftar;

    public HasilKuisAdapter(List<HasilKuis> daftar) {
        this.daftar = daftar;
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvSkor, tvWaktu, tvBadge;

        VH(@NonNull View v) {
            super(v);
            tvSkor = v.findViewById(R.id.tvSkorHasil);
            tvWaktu = v.findViewById(R.id.tvWaktuHasil);
            tvBadge = v.findViewById(R.id.tvBadgeHasil);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hasil_kuis, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        HasilKuis k = daftar.get(position);
        h.tvSkor.setText("Skor: " + k.skor);
        h.tvWaktu.setText(k.waktu);
        h.tvBadge.setVisibility(k.terbaik ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }
}
