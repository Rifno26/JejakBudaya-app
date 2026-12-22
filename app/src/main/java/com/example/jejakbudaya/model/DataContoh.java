package com.example.jejakbudaya.model;

import java.util.ArrayList;
import java.util.List;

public class DataContoh {
    // Data sementara. Di Tahap 6 diganti data dari server.
    // Koordinat hanya perkiraan: cek ulang di Google Maps.
    public static List<Lokasi> daftarLokasi() {
        List<Lokasi> daftar = new ArrayList<>();
        daftar.add(new Lokasi(1, "Keraton Yogyakarta", "DESTINASI",
                "Pusat budaya Jawa dan istana Kesultanan Ngayogyakarta Hadiningrat.", -7.8053, 110.3642, 150, "keraton"));
        daftar.add(new Lokasi(2, "Taman Sari", "DESTINASI",
                "Bekas taman istana air Kesultanan Yogyakarta.", -7.8100, 110.3591, 150, "tamansari"));
        daftar.add(new Lokasi(3, "Toko Batik", "UMKM",
                "Pusat kerajinan dan UMKM batik tulis khas Yogyakarta.", -7.7990, 110.3660, 100, "batik"));
        daftar.add(new Lokasi(4, "Warung Gudeg", "UMKM",
                "Kuliner legendaris gudeg khas Jogja.", -7.7930, 110.3658, 100, "gudeg"));
        daftar.add(new Lokasi(5, "Kampus UST", "DESTINASI",
                "Universitas Sarjanawiyata Tamansiswa Yogyakarta.", -7.8012, 110.3701, 150, "ust"));
        return daftar;
    }
}
