<?php
require "wajib_admin.php";

$gambar = trim($_POST['gambar'] ?? '');
$pertanyaan = trim($_POST['pertanyaan'] ?? '');
$jawaban = trim($_POST['jawaban_benar'] ?? '');
$poin = (int)($_POST['poin'] ?? 10);

if ($gambar === '' || $pertanyaan === '' || $jawaban === '' || $poin < 1) {
    balas(false, "Data soal tidak valid");
}

$stmt = mysqli_prepare($koneksi,
    "INSERT INTO soal_kuis (gambar, pertanyaan, jawaban_benar, poin) VALUES (?, ?, ?, ?)");
mysqli_stmt_bind_param($stmt, "sssi", $gambar, $pertanyaan, $jawaban, $poin);
if (mysqli_stmt_execute($stmt)) {
    balas(true, "Soal ditambahkan");
}
balas(false, "Gagal menyimpan soal");
