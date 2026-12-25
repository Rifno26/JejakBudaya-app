<?php
// Publik: tanpa id_admin (wisatawan melihat produk di halaman detail UMKM)
require "koneksi.php";

$idLokasi = (int)($_GET['id_lokasi'] ?? 0);
$stmt = mysqli_prepare($koneksi,
    "SELECT id_produk, nama_produk, harga, deskripsi FROM produk WHERE id_lokasi = ? ORDER BY nama_produk");
mysqli_stmt_bind_param($stmt, "i", $idLokasi);
mysqli_stmt_execute($stmt);
$hasil = mysqli_stmt_get_result($stmt);
$data = [];
while ($baris = mysqli_fetch_assoc($hasil)) {
    $data[] = $baris;
}
balas(true, "OK", $data);
