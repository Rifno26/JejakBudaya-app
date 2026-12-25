<?php
require "koneksi.php";

$nama = trim($_POST['nama'] ?? '');
$pesan = trim($_POST['pesan'] ?? '');

if ($nama === '' || $pesan === '') {
    balas(false, "Nama dan pesan wajib diisi");
}
if (mb_strlen($pesan) > 500) {
    balas(false, "Pesan maksimal 500 karakter");
}

$stmt = mysqli_prepare($koneksi,
    "INSERT INTO saran (nama, pesan, tgl_kirim) VALUES (?, ?, NOW())");
mysqli_stmt_bind_param($stmt, "ss", $nama, $pesan);

if (mysqli_stmt_execute($stmt)) {
    balas(true, "Terima kasih, saran Anda tersimpan");
} else {
    balas(false, "Gagal menyimpan saran");
}
