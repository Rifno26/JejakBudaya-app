<?php
require "koneksi.php";

$idKunjungan = (int)($_POST['id_kunjungan'] ?? 0);
$idPengguna = (int)($_POST['id_pengguna'] ?? 0);

if ($idKunjungan <= 0 || $idPengguna <= 0) {
    balas(false, "Data tidak lengkap");
}

// ambil nama berkas foto dulu (sekaligus memastikan data milik pengguna ini)
$cari = mysqli_prepare($koneksi,
    "SELECT foto_url FROM kunjungan WHERE id_kunjungan = ? AND id_pengguna = ?");
mysqli_stmt_bind_param($cari, "ii", $idKunjungan, $idPengguna);
mysqli_stmt_execute($cari);
$baris = mysqli_fetch_assoc(mysqli_stmt_get_result($cari));
if (!$baris) {
    balas(false, "Data tidak ditemukan");
}

$stmt = mysqli_prepare($koneksi,
    "DELETE FROM kunjungan WHERE id_kunjungan = ? AND id_pengguna = ?");
mysqli_stmt_bind_param($stmt, "ii", $idKunjungan, $idPengguna);

if (mysqli_stmt_execute($stmt)) {
    if (!empty($baris['foto_url'])) {
        // basename() mencegah path seperti ../../ keluar dari folder uploads
        @unlink(__DIR__ . "/uploads/" . basename($baris['foto_url']));
    }
    balas(true, "Kunjungan berhasil dihapus");
} else {
    balas(false, "Gagal menghapus kunjungan");
}
