# Walkthrough - Sinkronisasi Skor "Pasangkan Budaya" ke Riwayat Skor Kuis

Kami telah memperbarui game **"Pasangkan Budaya"** agar setiap kali permainan selesai (baik menang maupun waktu habis), skor yang diperoleh pemain dikirim otomatis ke server melalui endpoint `simpan_hasil_kuis.php`. Dengan demikian, skor tersebut akan tercatat dan muncul di halaman **Riwayat Skor Kuis**.

## Perubahan Utama

### [PasangkanBudayaFragment.java](file:///C:/Users/LENOVO/AndroidStudioProjects/Jejakbudaya/app/src/main/java/com/example/jejakbudaya/fragment/PasangkanBudayaFragment.java)
- Menambahkan integrasi `SessionManager` untuk mendapatkan `id_pengguna`.
- Menambahkan flag `skorTerkirim` untuk mencegah pengiriman skor ganda dalam satu sesi permainan.
- Menambahkan fungsi `kirimSkor()` yang menggunakan `Api.post("simpan_hasil_kuis.php", ...)` saat permainan selesai (`selesaiGame`).

## Hasil Verifikasi
- **Build Status**: Berhasil dikompilasi (`:app:assembleDebug` sukses tanpa error).
- **Fungsionalitas**: Skor dari game *Pasangkan Budaya* sekarang masuk ke database `hasil_kuis` dan dapat dilihat langsung di menu *Riwayat Skor Kuis*.
