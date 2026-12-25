<?php
require "koneksi.php";

$idPengguna = (int)($_GET['id_pengguna'] ?? 0);
if ($idPengguna <= 0) {
    balas(false, "id_pengguna wajib diisi");
}

$stmt = mysqli_prepare($koneksi,
    "SELECT k.id_kunjungan, k.id_lokasi, l.nama AS nama_lokasi, k.waktu_checkin,
            k.catatan, k.foto_url, k.status_verifikasi, k.poin_diperoleh
     FROM kunjungan k
     JOIN lokasi l ON l.id_lokasi = k.id_lokasi
     WHERE k.id_pengguna = ?
     ORDER BY k.waktu_checkin DESC");
mysqli_stmt_bind_param($stmt, "i", $idPengguna);
mysqli_stmt_execute($stmt);
$hasil = mysqli_stmt_get_result($stmt);

$data = [];
while ($baris = mysqli_fetch_assoc($hasil)) {
    $data[] = $baris;
}
balas(true, "OK", $data);
