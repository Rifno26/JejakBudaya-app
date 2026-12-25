<?php
require "koneksi.php";

$nama = trim($_POST['nama'] ?? '');
$email = trim($_POST['email'] ?? '');
$password = $_POST['password'] ?? '';

if ($nama === '' || $email === '' || $password === '') {
    balas(false, "Semua data wajib diisi");
}
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    balas(false, "Format email tidak valid");
}
if (strlen($password) < 6) {
    balas(false, "Kata sandi minimal 6 karakter");
}

$hash = password_hash($password, PASSWORD_DEFAULT);
$stmt = mysqli_prepare($koneksi,
    "INSERT INTO pengguna (nama, email, password_hash) VALUES (?, ?, ?)");
mysqli_stmt_bind_param($stmt, "sss", $nama, $email, $hash);

if (mysqli_stmt_execute($stmt)) {
    balas(true, "Registrasi berhasil");
} else {
    balas(false, "Email sudah terdaftar atau data gagal disimpan");
}
