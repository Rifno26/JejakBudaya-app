<?php
require "koneksi.php";

$idPengguna = (int)($_POST['id_pengguna'] ?? 0);
$idLokasi = (int)($_POST['id_lokasi'] ?? 0);
$lat = (float)($_POST['latitude'] ?? 0);
$lon = (float)($_POST['longitude'] ?? 0);
$catatan = substr(trim($_POST['catatan'] ?? ''), 0, 200);
$fotoBase64 = $_POST['foto'] ?? '';

if ($idPengguna <= 0 || $idLokasi <= 0 || $fotoBase64 === '') {
    balas(false, "Data check-in tidak lengkap");
}

// tolak check-in ganda pada lokasi dan hari yang sama
$cek = mysqli_prepare($koneksi,
    "SELECT id_kunjungan FROM kunjungan
     WHERE id_pengguna = ? AND id_lokasi = ? AND DATE(waktu_checkin) = CURDATE()");
mysqli_stmt_bind_param($cek, "ii", $idPengguna, $idLokasi);
mysqli_stmt_execute($cek);
mysqli_stmt_store_result($cek);
if (mysqli_stmt_num_rows($cek) > 0) {
    balas(false, "Anda sudah check-in di lokasi ini hari ini");
}

// validasi dan simpan foto
$biner = base64_decode($fotoBase64, true);
if ($biner === false || strlen($biner) > 2 * 1024 * 1024
    || getimagesizefromstring($biner) === false) {
    balas(false, "Foto tidak valid atau terlalu besar");
}
$folder = __DIR__ . "/uploads/";
if (!is_dir($folder)) { mkdir($folder, 0777, true); }
$namaFile = "bukti_" . $idPengguna . "_" . time() . ".jpg";
file_put_contents($folder . $namaFile, $biner);
$fotoUrl = "uploads/" . $namaFile;

$stmt = mysqli_prepare($koneksi,
    "INSERT INTO kunjungan (id_pengguna, id_lokasi, waktu_checkin, latitude, longitude, catatan, foto_url)
     VALUES (?, ?, NOW(), ?, ?, ?, ?)");
mysqli_stmt_bind_param($stmt, "iiddss", $idPengguna, $idLokasi, $lat, $lon, $catatan, $fotoUrl);

if (mysqli_stmt_execute($stmt)) {
    balas(true, "Check-in berhasil", ["idKunjungan" => mysqli_insert_id($koneksi)]);
} else {
    // simpan gagal: hapus foto yang sudah terlanjur ditulis
    @unlink($folder . $namaFile);
    balas(false, "Gagal menyimpan check-in (pengguna atau lokasi tidak ditemukan)");
}
