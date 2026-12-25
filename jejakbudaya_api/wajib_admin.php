<?php
// Pengecek peran. Di-require di awal SETIAP endpoint admin.
require_once "koneksi.php";

// Mendukung parameter id_admin maupun id_pengguna dari aplikasi Android
$idAdmin = (int)($_POST['id_admin'] ?? ($_GET['id_admin'] ?? ($_POST['id_pengguna'] ?? ($_GET['id_pengguna'] ?? 0))));

// Menggunakan nama kolom id_pengguna sesuai database Anda
$stmtAdmin = mysqli_prepare($koneksi, "SELECT peran FROM pengguna WHERE id_pengguna = ?");
mysqli_stmt_bind_param($stmtAdmin, "i", $idAdmin);
mysqli_stmt_execute($stmtAdmin);
$result = mysqli_stmt_get_result($stmtAdmin);
$rowAdmin = mysqli_fetch_assoc($result);

if (!$rowAdmin || $rowAdmin['peran'] !== 'ADMIN') {
    balas(false, "Akses ditolak: hanya Administrator");
}
?>