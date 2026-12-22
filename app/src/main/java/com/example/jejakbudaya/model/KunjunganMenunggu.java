package com.example.jejakbudaya.model;

/** Satu kunjungan berstatus MENUNGGU yang perlu diverifikasi admin. */
public class KunjunganMenunggu {
    public int id;
    public String namaPengguna, namaLokasi, waktu, catatan, fotoUrl;

    public KunjunganMenunggu(int id, String namaPengguna, String namaLokasi,
                             String waktu, String catatan, String fotoUrl) {
        this.id = id; this.namaPengguna = namaPengguna; this.namaLokasi = namaLokasi;
        this.waktu = waktu; this.catatan = catatan; this.fotoUrl = fotoUrl;
    }
}
