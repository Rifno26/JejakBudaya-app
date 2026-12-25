<?php
require "wajib_admin.php";

$idLokasi = (int)($_POST['id_lokasi'] ?? 0);
if ($idLokasi <= 0) {
    balas(false, "Data tidak valid");
}

$stmt = mysqli_prepare($koneksi, "DELETE FROM lokasi WHERE id_lokasi = ?");
mysqli_stmt_bind_param($stmt, "i", $idLokasi);
if (mysqli_stmt_execute($stmt)) {
    if (mysqli_stmt_affected_rows($stmt) === 1) {
        balas(true, "Lokasi dihapus");
    }
    balas(false, "Lokasi tidak ditemukan");
}
// 1451 = masih dirujuk tabel lain (foreign key dari kunjungan)
if (mysqli_errno($koneksi) === 1451) {
    balas(false, "Lokasi masih memiliki data kunjungan");
}
balas(false, "Gagal menghapus lokasi");
