<?php
require "koneksi.php";

$idPengguna = (int)($_POST['id_pengguna'] ?? 0);
$skor = (int)($_POST['skor'] ?? -1);

if ($idPengguna <= 0 || $skor < 0) {
    balas(false, "Data tidak lengkap");
}

$stmt = mysqli_prepare($koneksi,
    "INSERT INTO hasil_kuis (id_pengguna, skor, waktu_selesai) VALUES (?, ?, NOW())");
mysqli_stmt_bind_param($stmt, "ii", $idPengguna, $skor);

if (mysqli_stmt_execute($stmt)) {
    balas(true, "Skor berhasil disimpan");
} else {
    balas(false, "Gagal menyimpan skor (pengguna tidak ditemukan)");
}
