<?php
require "wajib_admin.php";

$idSoal = (int)($_POST['id_soal'] ?? 0);
if ($idSoal <= 0) {
    balas(false, "Data tidak valid");
}

$stmt = mysqli_prepare($koneksi, "DELETE FROM soal_kuis WHERE id_soal = ?");
mysqli_stmt_bind_param($stmt, "i", $idSoal);
if (mysqli_stmt_execute($stmt) && mysqli_stmt_affected_rows($stmt) === 1) {
    balas(true, "Soal dihapus");
}
balas(false, "Soal tidak ditemukan atau gagal dihapus");
