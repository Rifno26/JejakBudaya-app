<?php
require "wajib_admin.php";

$idKartu = (int)($_POST['id_kartu'] ?? 0);
if ($idKartu <= 0) {
    balas(false, "Data tidak valid");
}

$stmt = mysqli_prepare($koneksi, "DELETE FROM kartu_budaya WHERE id_kartu = ?");
mysqli_stmt_bind_param($stmt, "i", $idKartu);
if (mysqli_stmt_execute($stmt) && mysqli_stmt_affected_rows($stmt) === 1) {
    balas(true, "Kartu dihapus");
}
balas(false, "Kartu tidak ditemukan atau gagal dihapus");
