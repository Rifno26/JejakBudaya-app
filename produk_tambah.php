<?php
require "wajib_admin.php";

$idLokasi = (int)($_POST['id_lokasi'] ?? 0);
$nama = trim($_POST['nama_produk'] ?? '');
$harga = (int)($_POST['harga'] ?? 0);
$deskripsi = trim($_POST['deskripsi'] ?? '');

if ($idLokasi <= 0 || $nama === '' || $harga < 0) {
    balas(false, "Data produk tidak valid");
}

$stmt = mysqli_prepare($koneksi,
    "INSERT INTO produk (id_lokasi, nama_produk, harga, deskripsi) VALUES (?, ?, ?, ?)");
mysqli_stmt_bind_param($stmt, "isis", $idLokasi, $nama, $harga, $deskripsi);
if (mysqli_stmt_execute($stmt)) {
    balas(true, "Produk ditambahkan");
}
// 1452 = id_lokasi tidak ada
if (mysqli_errno($koneksi) === 1452) {
    balas(false, "Lokasi tidak ditemukan");
}
balas(false, "Gagal menyimpan produk");
