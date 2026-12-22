package com.example.jejakbudaya;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.fragment.AdminKartuFragment;
import com.example.jejakbudaya.fragment.AdminLokasiFragment;
import com.example.jejakbudaya.fragment.AdminSoalFragment;
import com.example.jejakbudaya.fragment.AdminVerifikasiFragment;
import com.example.jejakbudaya.network.SessionManager;

/** Dashboard Administrator: tiga menu (Lokasi, Soal Kuis, Verifikasi) dan tombol Keluar. */
public class AdminActivity extends AppCompatActivity {

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);

        // Pengaman tambahan di sisi aplikasi. Pengaman yang sebenarnya ada di server
        // (wajib_admin.php), karena pengecekan di aplikasi saja bisa dilewati.
        if (!session.sudahLogin() || !"ADMIN".equals(session.getPeran())) {
            keLogin();
            return;
        }

        setContentView(R.layout.activity_admin);

        if (savedInstanceState == null) {
            tampilkan(new AdminLokasiFragment());
        }

        findViewById(R.id.btnAdminLokasi).setOnClickListener(v -> tampilkan(new AdminLokasiFragment()));
        findViewById(R.id.btnAdminSoal).setOnClickListener(v -> tampilkan(new AdminSoalFragment()));
        findViewById(R.id.btnAdminVerifikasi).setOnClickListener(v -> tampilkan(new AdminVerifikasiFragment()));
        findViewById(R.id.btnAdminKartu).setOnClickListener(v -> tampilkan(new AdminKartuFragment()));
        findViewById(R.id.btnAdminKeluar).setOnClickListener(v -> {
            session.keluar();
            keLogin();
        });
    }

    // Menu admin sejajar (bukan bertingkat), jadi diganti tanpa back stack
    private void tampilkan(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.adminContainer, fragment)
                .commit();
    }

    private void keLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
