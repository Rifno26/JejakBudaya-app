<?php
require "wajib_admin.php";

$idProduk = (int)($_POST['id_produk'] ?? 0);
if ($idProduk <= 0) {
    balas(false, "Data tidak valid");
}

$stmt = mysqli_prepare($koneksi, "DELETE FROM produk WHERE id_produk = ?");
mysqli_stmt_bind_param($stmt, "i", $idProduk);
if (mysqli_stmt_execute($stmt) && mysqli_stmt_affected_rows($stmt) === 1) {
    balas(true, "Produk dihapus");
}
balas(false, "Produk tidak ditemukan atau gagal dihapus");
