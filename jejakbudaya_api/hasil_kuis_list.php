<?php
// UC-14 (Melihat Skor dan Peringkat): panduan menyederhanakan "peringkat" menjadi
// skor sendiri dari waktu ke waktu, jadi endpoint ini hanya mengembalikan riwayat
// skor milik satu pengguna (bukan papan peringkat antar pengguna).
require "koneksi.php";

$idPengguna = (int)($_GET['id_pengguna'] ?? 0);
if ($idPengguna <= 0) {
    balas(false, "id_pengguna wajib diisi");
}

$stmt = mysqli_prepare($koneksi,
    "SELECT id_hasil, skor, waktu_selesai FROM hasil_kuis
     WHERE id_pengguna = ? ORDER BY waktu_selesai DESC");
mysqli_stmt_bind_param($stmt, "i", $idPengguna);
mysqli_stmt_execute($stmt);
$hasil = mysqli_stmt_get_result($stmt);

$data = [];
$skorTertinggi = -1;
while ($baris = mysqli_fetch_assoc($hasil)) {
    $data[] = $baris;
    if ((int)$baris['skor'] > $skorTertinggi) $skorTertinggi = (int)$baris['skor'];
}
// "Peringkat" disederhanakan: tandai percobaan dengan skor tertinggi milik sendiri
foreach ($data as &$baris) {
    $baris['terbaik'] = ((int)$baris['skor'] === $skorTertinggi && $skorTertinggi >= 0);
}
balas(true, "OK", $data);
