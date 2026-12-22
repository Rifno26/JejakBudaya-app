package com.example.jejakbudaya.model;

public class SoalKuis {
    public int id, poin;
    public String gambar;        // nama file di res/drawable, tanpa ekstensi
    public String pertanyaan, jawabanBenar;

    public SoalKuis(int id, String gambar, String pertanyaan, String jawabanBenar, int poin) {
        this.id = id;
        this.gambar = gambar;
        this.pertanyaan = pertanyaan;
        this.jawabanBenar = jawabanBenar;
        this.poin = poin;
    }
}
