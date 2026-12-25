package com.example.jejakbudaya;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.jejakbudaya.network.Api;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNama, etEmail, etPassword;
    private Button btnDaftar;
    private ProgressBar progress;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNama = findViewById(R.id.etNamaReg);
        etEmail = findViewById(R.id.etEmailReg);
        etPassword = findViewById(R.id.etPasswordReg);
        btnDaftar = findViewById(R.id.btnDaftarReg);
        progress = findViewById(R.id.progressReg);
        tvError = findViewById(R.id.tvErrorReg);

        btnDaftar.setOnClickListener(v -> daftar());
    }

    private void daftar() {
        final String nama = etNama.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString();

        if (nama.isEmpty()) { etNama.setError("Nama wajib diisi"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Kata sandi minimal 6 karakter");
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnDaftar.setEnabled(false);
        tvError.setVisibility(View.GONE);

        Map<String, String> p = new HashMap<>();
        p.put("nama", nama);
        p.put("email", email);
        p.put("password", password);

        Api.post(this, "register.php", p, 10000, new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) {
                Toast.makeText(RegisterActivity.this,
                        "Registrasi berhasil. Silakan login.", Toast.LENGTH_LONG).show();
                finish(); // kembali ke halaman login
            }

            @Override
            public void onDitolak(String pesan) {
                selesai();
                Toast.makeText(RegisterActivity.this, pesan, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onGagal(String pesan) {
                selesai();
                tvError.setText(pesan + " Tekan Daftar untuk mencoba lagi.");
                tvError.setVisibility(View.VISIBLE);
            }
        });
    }

    private void selesai() {
        progress.setVisibility(View.GONE);
        btnDaftar.setEnabled(true);
    }
}
