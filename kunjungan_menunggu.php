<?php
require "wajib_admin.php";

$hasil = mysqli_query($koneksi,
    "SELECT k.id_kunjungan, p.nama AS nama_pengguna, l.nama AS nama_lokasi,
            k.waktu_checkin, k.catatan, k.foto_url
     FROM kunjungan k
     JOIN pengguna p ON p.id_pengguna = k.id_pengguna
     JOIN lokasi l ON l.id_lokasi = k.id_lokasi
     WHERE k.status_verifikasi = 'MENUNGGU'
     ORDER BY k.waktu_checkin ASC");
$data = [];
while ($baris = mysqli_fetch_assoc($hasil)) {
    $data[] = $baris;
}
balas(true, "OK", $data);
