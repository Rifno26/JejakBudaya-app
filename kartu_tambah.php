<?php
require "wajib_admin.php";

$gambar = trim($_POST['gambar'] ?? '');
$nama = trim($_POST['nama'] ?? '');

if ($gambar === '' || $nama === '') {
    balas(false, "Data kartu tidak valid");
}

$stmt = mysqli_prepare($koneksi, "INSERT INTO kartu_budaya (gambar, nama) VALUES (?, ?)");
mysqli_stmt_bind_param($stmt, "ss", $gambar, $nama);
if (mysqli_stmt_execute($stmt)) {
    balas(true, "Kartu ditambahkan");
}
balas(false, "Gagal menyimpan kartu");
