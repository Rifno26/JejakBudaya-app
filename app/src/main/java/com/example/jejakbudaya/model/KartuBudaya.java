package com.example.jejakbudaya.model;

/** Satu kartu budaya: gambar (nama file drawable) dan nama tampilan. Dipakai khusus
 *  oleh game Pasangkan Budaya, terpisah dari soal Kuis Gambar. */
public class KartuBudaya {
    public int id;
    public String gambar, nama;

    public KartuBudaya(int id, String gambar, String nama) {
        this.id = id;
        this.gambar = gambar;
        this.nama = nama;
    }
}
