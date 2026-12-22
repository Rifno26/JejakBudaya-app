package com.example.jejakbudaya.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.Volley;
import com.example.jejakbudaya.R;
import com.example.jejakbudaya.model.KunjunganMenunggu;
import com.example.jejakbudaya.network.ApiConfig;

import java.util.List;

/** Daftar kunjungan menunggu verifikasi: foto bukti, info, tombol Setujui dan Tolak. */
public class AdminKunjunganAdapter extends RecyclerView.Adapter<AdminKunjunganAdapter.VH> {

    public interface Aksi {
        void setujui(KunjunganMenunggu k);
        void tolak(KunjunganMenunggu k);
    }

    private static RequestQueue antrianGambar;

    private final List<KunjunganMenunggu> daftar;
    private final Aksi aksi;

    public AdminKunjunganAdapter(List<KunjunganMenunggu> daftar, Aksi aksi) {
        this.daftar = daftar;
        this.aksi = aksi;
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivBukti;
        final TextView tvInfo, tvWaktu, tvCatatan, tvFotoGagal;
        final Button btnSetujui, btnTolak;

        VH(@NonNull View v) {
            super(v);
            ivBukti = v.findViewById(R.id.ivBuktiAdmin);
            tvInfo = v.findViewById(R.id.tvInfoKunjungan);
            tvWaktu = v.findViewById(R.id.tvWaktuKunjungan);
            tvCatatan = v.findViewById(R.id.tvCatatanKunjungan);
            tvFotoGagal = v.findViewById(R.id.tvFotoGagal);
            btnSetujui = v.findViewById(R.id.btnSetujui);
            btnTolak = v.findViewById(R.id.btnTolak);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_kunjungan, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        KunjunganMenunggu k = daftar.get(position);
        h.tvInfo.setText(k.namaPengguna + " di " + k.namaLokasi);
        h.tvWaktu.setText(k.waktu);
        h.tvCatatan.setText(k.catatan.isEmpty() ? "Tanpa catatan" : "Catatan: " + k.catatan);
        h.btnSetujui.setOnClickListener(v -> aksi.setujui(k));
        h.btnTolak.setOnClickListener(v -> aksi.tolak(k));
        muatFoto(h, k);
    }

    // Foto dimuat dari server dengan ImageRequest bawaan Volley (tanpa library tambahan).
    // RecyclerView memakai ulang tampilan, jadi url dicatat di tag: balasan yang datang
    // terlambat untuk baris lain diabaikan supaya foto tidak tertukar.
    private void muatFoto(VH h, KunjunganMenunggu k) {
        h.ivBukti.setImageDrawable(null);
        h.tvFotoGagal.setVisibility(View.GONE);
        if (k.fotoUrl.isEmpty()) {
            h.tvFotoGagal.setText("Tidak ada foto");
            h.tvFotoGagal.setVisibility(View.VISIBLE);
            return;
        }
        final String url = ApiConfig.BASE_URL + k.fotoUrl;
        h.ivBukti.setTag(url);

        Context app = h.itemView.getContext().getApplicationContext();
        if (antrianGambar == null) antrianGambar = Volley.newRequestQueue(app);

        ImageRequest req = new ImageRequest(url,
                (Bitmap bitmap) -> {
                    if (url.equals(h.ivBukti.getTag())) h.ivBukti.setImageBitmap(bitmap);
                },
                800, 800, ImageView.ScaleType.CENTER_INSIDE, Bitmap.Config.RGB_565,
                error -> {
                    if (url.equals(h.ivBukti.getTag())) {
                        h.tvFotoGagal.setText("Foto gagal dimuat");
                        h.tvFotoGagal.setVisibility(View.VISIBLE);
                    }
                });
        antrianGambar.add(req);
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }
}
