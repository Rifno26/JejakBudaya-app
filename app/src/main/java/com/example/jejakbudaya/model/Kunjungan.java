package com.example.jejakbudaya.model;

public class Kunjungan {
    public int id, idLokasi, poin;
    public String namaLokasi, waktu, catatan, fotoUrl, status;

    public Kunjungan(int id, int idLokasi, String namaLokasi, String waktu,
                     String catatan, String fotoUrl, String status, int poin) {
        this.id = id;
        this.idLokasi = idLokasi;
        this.namaLokasi = namaLokasi;
        this.waktu = waktu;
        this.catatan = catatan;
        this.fotoUrl = fotoUrl;
        this.status = status;
        this.poin = poin;
    }
}
