package com.example.jejakbudaya;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.jejakbudaya.fragment.BerandaFragment;
import com.example.jejakbudaya.fragment.PetaFragment;
import com.example.jejakbudaya.fragment.ProfilFragment;
import com.example.jejakbudaya.fragment.RiwayatFragment;
import com.example.jejakbudaya.fragment.RuteFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Hanya saat pertama dibuat. Saat layar diputar, Android memulihkan
        // Fragment sendiri; tanpa pengecekan ini Fragment akan ditumpuk dua kali.
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new BerandaFragment())
                    .commit();
        }

        Button btnBeranda = findViewById(R.id.btnBeranda);
        Button btnPeta = findViewById(R.id.btnPeta);
        Button btnRute = findViewById(R.id.btnRute);
        Button btnRiwayat = findViewById(R.id.btnRiwayat);
        Button btnProfil = findViewById(R.id.btnProfil);

        btnBeranda.setOnClickListener(v -> tampilkanFragment(new BerandaFragment()));
        btnPeta.setOnClickListener(v -> tampilkanFragment(new PetaFragment()));
        btnRute.setOnClickListener(v -> tampilkanFragment(new RuteFragment()));
        btnRiwayat.setOnClickListener(v -> tampilkanFragment(new RiwayatFragment()));
        btnProfil.setOnClickListener(v -> tampilkanFragment(new ProfilFragment()));
    }

    // Dipakai juga oleh Fragment lain (mis. Beranda membuka Detail)
    public void tampilkanFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }
}
