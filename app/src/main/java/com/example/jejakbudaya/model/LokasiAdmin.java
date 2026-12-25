package com.example.jejakbudaya.model;

/** Lokasi untuk layar admin. Berbeda dengan Lokasi biasa, ini menyimpan alamat
 *  supaya saat diubah, alamat lama tidak hilang. */
public class LokasiAdmin {
    public int id, radius;
    public String nama, jenis, deskripsi, alamat;
    public double latitude, longitude;

    public LokasiAdmin(int id, String nama, String jenis, String deskripsi, String alamat,
                       double latitude, double longitude, int radius) {
        this.id = id; this.nama = nama; this.jenis = jenis; this.deskripsi = deskripsi;
        this.alamat = alamat; this.latitude = latitude; this.longitude = longitude;
        this.radius = radius;
    }
}
