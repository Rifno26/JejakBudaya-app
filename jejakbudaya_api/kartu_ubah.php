<?php
require "wajib_admin.php";

$idKartu = (int)($_POST['id_kartu'] ?? 0);
$gambar = trim($_POST['gambar'] ?? '');
$nama = trim($_POST['nama'] ?? '');

if ($idKartu <= 0 || $gambar === '' || $nama === '') {
    balas(false, "Data kartu tidak valid");
}

$stmt = mysqli_prepare($koneksi,
    "UPDATE kartu_budaya SET gambar = ?, nama = ? WHERE id_kartu = ?");
mysqli_stmt_bind_param($stmt, "ssi", $gambar, $nama, $idKartu);
if (!mysqli_stmt_execute($stmt)) {
    balas(false, "Gagal menyimpan perubahan");
}
$cek = mysqli_prepare($koneksi, "SELECT 1 FROM kartu_budaya WHERE id_kartu = ?");
mysqli_stmt_bind_param($cek, "i", $idKartu);
mysqli_stmt_execute($cek);
if (!mysqli_fetch_assoc(mysqli_stmt_get_result($cek))) {
    balas(false, "Kartu tidak ditemukan");
}
balas(true, "Kartu diperbarui");
