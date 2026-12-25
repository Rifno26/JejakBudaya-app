package com.example.jejakbudaya.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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
import com.example.jejakbudaya.network.Api;
import com.example.jejakbudaya.network.SessionManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Kerangka bersama untuk layar admin berbentuk daftar (Lokasi, Soal Kuis, Verifikasi).
 * Yang sama di ketiganya ditulis sekali di sini: memuat daftar, keadaan loading / kosong /
 * gagal, mengirim perintah ke server, dan dialog konfirmasi. Subclass hanya mengisi yang
 * berbeda: endpoint, cara membaca JSON, tampilan item, dan form.
 */
public abstract class AdminDaftarFragment<T> extends Fragment {

    protected final List<T> daftar = new ArrayList<>();
    protected SessionManager session;

    private RecyclerView.Adapter<?> adapter;
    private ProgressBar progress;
    private TextView tvKosong, tvError;
    private View layoutError;
    private AlertDialog dialogForm; // form yang sedang terbuka (ditutup saat layar hilang)

    protected AdminDaftarFragment() {
        super(R.layout.fragment_admin_daftar);
    }

    // ----- yang diisi subclass -----
    protected abstract String judul();
    protected abstract String petunjuk();
    protected abstract String pesanKosong();
    /** Teks tombol tambah, atau null kalau layar ini tidak punya tombol tambah. */
    protected abstract String labelTambah();
    protected abstract String endpointDaftar();
    protected abstract T dariJson(JSONObject o) throws JSONException;
    protected abstract RecyclerView.Adapter<?> buatAdapter();
    protected void saatTambah() { }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());

        ((TextView) view.findViewById(R.id.tvJudulAdmin)).setText(judul());
        ((TextView) view.findViewById(R.id.tvPetunjukAdmin)).setText(petunjuk());

        Button btnTambah = view.findViewById(R.id.btnTambahAdmin);
        String label = labelTambah();
        if (label == null) {
            btnTambah.setVisibility(View.GONE);
        } else {
            btnTambah.setText(label);
            btnTambah.setOnClickListener(v -> saatTambah());
        }

        progress = view.findViewById(R.id.progressAdmin);
        tvKosong = view.findViewById(R.id.tvKosongAdmin);
        tvKosong.setText(pesanKosong());
        tvError = view.findViewById(R.id.tvErrorAdmin);
        layoutError = view.findViewById(R.id.layoutErrorAdmin);

        RecyclerView rv = view.findViewById(R.id.rvAdmin);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = buatAdapter();
        rv.setAdapter(adapter);

        view.findViewById(R.id.btnCobaLagiAdmin).setOnClickListener(v -> muat());
        muat();
    }

    // ===================== MEMUAT DAFTAR =====================

    protected void muat() {
        progress.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        tvKosong.setVisibility(View.GONE);

        Api.get(requireContext(), endpointDaftar(), new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) throws JSONException {
                if (getView() == null) return; // layar sudah ditinggalkan
                JSONArray arr = json.getJSONArray("data");
                List<T> baru = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    baru.add(dariJson(arr.getJSONObject(i)));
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

    // ===================== MENGIRIM PERINTAH =====================

    /**
     * Kirim tambah / ubah / hapus / verifikasi ke server. id_admin ditambahkan otomatis
     * (server memeriksa peran dari id ini). Kalau dikirim dari sebuah form, tombol Simpan
     * dimatikan selama proses (cegah klik ganda); form ditutup hanya kalau berhasil,
     * jadi isian tidak hilang saat gagal.
     */
    protected void kirim(String endpoint, Map<String, String> params, @Nullable AlertDialog form) {
        params.put("id_admin", String.valueOf(session.getId()));
        final Button simpan = form != null ? form.getButton(AlertDialog.BUTTON_POSITIVE) : null;
        if (simpan != null) simpan.setEnabled(false);

        Api.post(requireContext(), endpoint, params, 10000, new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) {
                if (getView() == null) return;
                if (form != null) form.dismiss();
                info(json.optString("message", "Berhasil"));
                muat();
            }

            @Override
            public void onDitolak(String pesan) {
                if (getView() == null) return;
                if (simpan != null) simpan.setEnabled(true);
                info(pesan);
            }

            @Override
            public void onGagal(String pesan) {
                if (getView() == null) return;
                if (simpan != null) simpan.setEnabled(true);
                info(pesan);
            }
        });
    }

    // ===================== BANTUAN DIALOG =====================

    protected void info(String pesan) {
        Toast.makeText(requireContext(), pesan, Toast.LENGTH_LONG).show();
    }

    protected void konfirmasi(String judul, String pesan, String labelYa, Runnable aksi) {
        new AlertDialog.Builder(requireContext())
                .setTitle(judul)
                .setMessage(pesan)
                .setPositiveButton(labelYa, (d, w) -> aksi.run())
                .setNegativeButton("Batal", null)
                .show();
    }

    protected void tampilkanForm(AlertDialog d) {
        dialogForm = d;
        d.show();
    }

    protected static String teks(JSONObject o, String kunci) {
        return o.isNull(kunci) ? "" : o.optString(kunci, "");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dialogForm != null && dialogForm.isShowing()) dialogForm.dismiss();
        dialogForm = null;
    }
}
