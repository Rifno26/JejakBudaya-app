package com.example.jejakbudaya.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.LoginActivity;
import com.example.jejakbudaya.R;
import com.example.jejakbudaya.network.Api;
import com.example.jejakbudaya.network.SessionManager;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ProfilFragment extends Fragment {

    public ProfilFragment() {
        super(R.layout.fragment_profil);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SessionManager session = new SessionManager(requireContext());

        ((TextView) view.findViewById(R.id.tvSapaan)).setText("Halo, " + session.getNama());

        EditText etNama = view.findViewById(R.id.etNamaSaran);
        EditText etPesan = view.findViewById(R.id.etPesanSaran);
        Button btnKirim = view.findViewById(R.id.btnKirimSaran);
        TextView tvHasil = view.findViewById(R.id.tvHasilSaran);

        // isi awal nama dari akun; hanya saat pertama dibuat agar rotasi tidak menimpa ketikan
        if (savedInstanceState == null) etNama.setText(session.getNama());

        btnKirim.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String pesan = etPesan.getText().toString().trim();

            if (TextUtils.isEmpty(nama)) {
                etNama.setError("Nama wajib diisi");
                etNama.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(pesan)) {
                etPesan.setError("Pesan wajib diisi");
                etPesan.requestFocus();
                return;
            }

            btnKirim.setEnabled(false);
            tvHasil.setText("Mengirim...");

            Map<String, String> p = new HashMap<>();
            p.put("nama", nama);
            p.put("pesan", pesan);

            Api.post(requireContext(), "saran_kirim.php", p, 10000, new Api.Callback() {
                @Override
                public void onSukses(JSONObject json) {
                    if (getView() == null) return;
                    btnKirim.setEnabled(true);
                    tvHasil.setText(json.optString("message"));
                    etPesan.setText("");
                }

                @Override
                public void onDitolak(String pesan) {
                    if (getView() == null) return;
                    btnKirim.setEnabled(true);
                    tvHasil.setText(pesan);
                }

                @Override
                public void onGagal(String pesan) {
                    if (getView() == null) return;
                    btnKirim.setEnabled(true);
                    tvHasil.setText(pesan + " Tekan Kirim untuk mencoba lagi.");
                }
            });
        });

        view.findViewById(R.id.btnKeluar).setOnClickListener(v -> {
            session.keluar();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}
