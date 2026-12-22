package com.example.jejakbudaya;

import android.content.Intent;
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
import com.example.jejakbudaya.network.SessionManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnDaftar, btnCobaLagi;
    private ProgressBar progress;
    private TextView tvError;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);

        // Sudah login sebelumnya: langsung ke halaman utama
        if (session.sudahLogin()) {
            bukaHalamanUtama(session.getPeran());
            return;
        }

        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnDaftar = findViewById(R.id.btnDaftar);
        btnCobaLagi = findViewById(R.id.btnCobaLagi);
        progress = findViewById(R.id.progress);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(v -> login());
        btnCobaLagi.setOnClickListener(v -> login());
        btnDaftar.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        final String email = etEmail.getText().toString().trim();
        final String password = etPassword.getText().toString();

        // Validasi di Android dulu sebelum memanggil server
        if (email.isEmpty()) {
            etEmail.setError("Email wajib diisi");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Format email tidak valid");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Kata sandi wajib diisi");
            return;
        }

        aturTampilan(true, null);

        Map<String, String> p = new HashMap<>();
        p.put("email", email);
        p.put("password", password);

        Api.post(this, "login.php", p, 10000, new Api.Callback() {
            @Override
            public void onSukses(JSONObject json) throws JSONException {
                JSONObject data = json.getJSONObject("data");
                String peran = data.getString("peran");
                session.simpan(data.getInt("idPengguna"), data.getString("nama"), peran);
                bukaHalamanUtama(peran);
            }

            @Override
            public void onDitolak(String pesan) {
                aturTampilan(false, null);
                Toast.makeText(LoginActivity.this, pesan, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onGagal(String pesan) {
                aturTampilan(false, pesan); // tampilkan pesan dan tombol Coba Lagi
            }
        });
    }

    // memuat = true: tampilkan ProgressBar dan matikan tombol (cegah klik ganda)
    private void aturTampilan(boolean memuat, String pesanGagal) {
        progress.setVisibility(memuat ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!memuat);
        btnDaftar.setEnabled(!memuat);
        boolean gagal = pesanGagal != null;
        tvError.setVisibility(gagal ? View.VISIBLE : View.GONE);
        btnCobaLagi.setVisibility(gagal ? View.VISIBLE : View.GONE);
        if (gagal) tvError.setText(pesanGagal);
    }

    // ADMIN ke dashboard Administrator, selain itu ke halaman wisatawan
    private void bukaHalamanUtama(String peran) {
        Intent tujuan = "ADMIN".equals(peran)
                ? new Intent(this, AdminActivity.class)
                : new Intent(this, MainActivity.class);
        startActivity(tujuan);
        finish();
    }
}
