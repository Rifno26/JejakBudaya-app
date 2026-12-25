<?php
require "wajib_admin.php";

$idLokasi = (int)($_POST['id_lokasi'] ?? 0);
$nama = trim($_POST['nama'] ?? '');
$jenis = $_POST['jenis'] ?? '';
$deskripsi = trim($_POST['deskripsi'] ?? '');
$alamat = trim($_POST['alamat'] ?? '');
$lat = $_POST['latitude'] ?? '';
$lon = $_POST['longitude'] ?? '';
$radius = (int)($_POST['radius_checkin'] ?? 100);

if ($idLokasi <= 0 || $nama === '' || !in_array($jenis, ['DESTINASI', 'UMKM'], true)
    || !is_numeric($lat) || !is_numeric($lon) || $radius < 10
    || (float)$lat < -90 || (float)$lat > 90 || (float)$lon < -180 || (float)$lon > 180) {
    balas(false, "Data lokasi tidak valid");
}
$latF = (float)$lat;
$lonF = (float)$lon;

$stmt = mysqli_prepare($koneksi,
    "UPDATE lokasi SET nama = ?, jenis = ?, deskripsi = ?, alamat = ?,
            latitude = ?, longitude = ?, radius_checkin = ?
     WHERE id_lokasi = ?");
mysqli_stmt_bind_param($stmt, "ssssddii", $nama, $jenis, $deskripsi, $alamat,
    $latF, $lonF, $radius, $idLokasi);
if (!mysqli_stmt_execute($stmt)) {
    balas(false, "Gagal menyimpan perubahan");
}
// affected_rows = 0 bisa berarti id tidak ada ATAU data tidak berubah, jadi cek id terpisah
$cek = mysqli_prepare($koneksi, "SELECT 1 FROM lokasi WHERE id_lokasi = ?");
mysqli_stmt_bind_param($cek, "i", $idLokasi);
mysqli_stmt_execute($cek);
if (!mysqli_fetch_assoc(mysqli_stmt_get_result($cek))) {
    balas(false, "Lokasi tidak ditemukan");
}
balas(true, "Lokasi diperbarui");
