<?php
require "koneksi.php";

$email = trim($_POST['email'] ?? '');
$password = $_POST['password'] ?? '';

if ($email === '' || $password === '') {
    balas(false, "Email dan kata sandi wajib diisi");
}

$stmt = mysqli_prepare($koneksi,
    "SELECT id_pengguna, nama, password_hash, peran FROM pengguna WHERE email = ?");
mysqli_stmt_bind_param($stmt, "s", $email);
mysqli_stmt_execute($stmt);
$user = mysqli_fetch_assoc(mysqli_stmt_get_result($stmt));

if ($user && password_verify($password, $user['password_hash'])) {
    balas(true, "Login berhasil", [
        "idPengguna" => (int)$user['id_pengguna'],
        "nama" => $user['nama'],
        "peran" => $user['peran']
    ]);
} else {
    // pesan sengaja sama untuk email salah maupun sandi salah
    balas(false, "Email atau kata sandi salah");
}
