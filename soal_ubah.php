<?php
require "wajib_admin.php";

$idSoal = (int)($_POST['id_soal'] ?? 0);
$gambar = trim($_POST['gambar'] ?? '');
$pertanyaan = trim($_POST['pertanyaan'] ?? '');
$jawaban = trim($_POST['jawaban_benar'] ?? '');
$poin = (int)($_POST['poin'] ?? 10);

if ($idSoal <= 0 || $gambar === '' || $pertanyaan === '' || $jawaban === '' || $poin < 1) {
    balas(false, "Data soal tidak valid");
}

$stmt = mysqli_prepare($koneksi,
    "UPDATE soal_kuis SET gambar = ?, pertanyaan = ?, jawaban_benar = ?, poin = ?
     WHERE id_soal = ?");
mysqli_stmt_bind_param($stmt, "sssii", $gambar, $pertanyaan, $jawaban, $poin, $idSoal);
if (!mysqli_stmt_execute($stmt)) {
    balas(false, "Gagal menyimpan perubahan");
}
$cek = mysqli_prepare($koneksi, "SELECT 1 FROM soal_kuis WHERE id_soal = ?");
mysqli_stmt_bind_param($cek, "i", $idSoal);
mysqli_stmt_execute($cek);
if (!mysqli_fetch_assoc(mysqli_stmt_get_result($cek))) {
    balas(false, "Soal tidak ditemukan");
}
balas(true, "Soal diperbarui");
