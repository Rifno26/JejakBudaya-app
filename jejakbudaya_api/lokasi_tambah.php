<?php
require "wajib_admin.php";

$nama = trim($_POST['nama'] ?? '');
$jenis = $_POST['jenis'] ?? '';
$deskripsi = trim($_POST['deskripsi'] ?? '');
$alamat = trim($_POST['alamat'] ?? '');
$lat = $_POST['latitude'] ?? '';
$lon = $_POST['longitude'] ?? '';
$radius = (int)($_POST['radius_checkin'] ?? 100);

if ($nama === '' || !in_array($jenis, ['DESTINASI', 'UMKM'], true)
    || !is_numeric($lat) || !is_numeric($lon) || $radius < 10
    || (float)$lat < -90 || (float)$lat > 90 || (float)$lon < -180 || (float)$lon > 180) {
    balas(false, "Data lokasi tidak valid");
}
$latF = (float)$lat;
$lonF = (float)$lon;

$stmt = mysqli_prepare($koneksi,
    "INSERT INTO lokasi (nama, jenis, deskripsi, alamat, latitude, longitude, radius_checkin)
     VALUES (?, ?, ?, ?, ?, ?, ?)");
mysqli_stmt_bind_param($stmt, "ssssddi", $nama, $jenis, $deskripsi, $alamat, $latF, $lonF, $radius);
if (mysqli_stmt_execute($stmt)) {
    balas(true, "Lokasi ditambahkan");
}
balas(false, "Gagal menyimpan lokasi");
