package com.example.jejakbudaya.model;

/** Satu riwayat permainan Kuis Gambar (UC-14: Melihat Skor dan Peringkat). */
public class HasilKuis {
    public int id, skor;
    public String waktu;
    public boolean terbaik; // skor tertinggi milik pengguna ini

    public HasilKuis(int id, int skor, String waktu, boolean terbaik) {
        this.id = id;
        this.skor = skor;
        this.waktu = waktu;
        this.terbaik = terbaik;
    }
}
