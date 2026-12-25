package com.example.jejakbudaya.model;

public class PosisiRombongan {
    public String kodePeserta, namaPeserta, status, statusAwal;
    public String sumberData; // "SIMULASI" atau "GPS"
    public double latitude, longitude;
    public double awalLat, awalLon;
    public int warnaMarker;
    public long intervalMs;      // jeda antar pembaruan posisi
    public float jarakKeTujuan;  // diisi saat dihitung
    public boolean tiba;

    public PosisiRombongan(String kode, String nama, String status, String sumberData,
                           double lat, double lon, int warna, long intervalMs) {
        this.kodePeserta = kode;
        this.namaPeserta = nama;
        this.status = status;
        this.statusAwal = status;
        this.sumberData = sumberData;
        this.latitude = lat;
        this.longitude = lon;
        this.awalLat = lat;
        this.awalLon = lon;
        this.warnaMarker = warna;
        this.intervalMs = intervalMs;
    }

    public boolean punyaPosisi() {
        return !Double.isNaN(latitude) && !Double.isNaN(longitude);
    }

    public void reset() {
        latitude = awalLat;
        longitude = awalLon;
        status = statusAwal;
        tiba = false;
    }
}
