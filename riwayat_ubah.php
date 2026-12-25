<?php
require "koneksi.php";

$idKunjungan = (int)($_POST['id_kunjungan'] ?? 0);
$idPengguna = (int)($_POST['id_pengguna'] ?? 0);
$catatan = trim($_POST['catatan'] ?? '');

if ($idKunjungan <= 0 || $idPengguna <= 0) {
    balas(false, "Data tidak lengkap");
}
if (mb_strlen($catatan) > 200) {
    balas(false, "Catatan maksimal 200 karakter");
}

// hanya pemilik kunjungan yang boleh mengubah (klausa id_pengguna)
$stmt = mysqli_prepare($koneksi,
    "UPDATE kunjungan SET catatan = ? WHERE id_kunjungan = ? AND id_pengguna = ?");
mysqli_stmt_bind_param($stmt, "sii", $catatan, $idKunjungan, $idPengguna);

if (!mysqli_stmt_execute($stmt)) {
    balas(false, "Gagal mengubah catatan");
}
if (mysqli_stmt_affected_rows($stmt) === 0) {
    balas(false, "Data tidak ditemukan atau catatan tidak berubah");
}
balas(true, "Catatan berhasil diubah");
