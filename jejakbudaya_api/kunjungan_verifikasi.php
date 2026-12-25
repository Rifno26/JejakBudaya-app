<?php
require "wajib_admin.php";

$idKunjungan = (int)($_POST['id_kunjungan'] ?? 0);
$status = $_POST['status'] ?? '';
$poin = ($status === 'DISETUJUI') ? 10 : 0; // poin per kunjungan yang disetujui

if ($idKunjungan <= 0 || !in_array($status, ['DISETUJUI', 'DITOLAK'], true)) {
    balas(false, "Data verifikasi tidak valid");
}

// AND status_verifikasi = 'MENUNGGU' mencegah poin ditambahkan dua kali
$stmt = mysqli_prepare($koneksi,
    "UPDATE kunjungan SET status_verifikasi = ?, poin_diperoleh = ?
     WHERE id_kunjungan = ? AND status_verifikasi = 'MENUNGGU'");
mysqli_stmt_bind_param($stmt, "sii", $status, $poin, $idKunjungan);
mysqli_stmt_execute($stmt);

if (mysqli_stmt_affected_rows($stmt) === 1) {
    if ($poin > 0) {
        $p = mysqli_prepare($koneksi,
            "UPDATE pengguna SET total_poin = total_poin + ?
             WHERE id_pengguna = (SELECT id_pengguna FROM kunjungan WHERE id_kunjungan = ?)");
        mysqli_stmt_bind_param($p, "ii", $poin, $idKunjungan);
        mysqli_stmt_execute($p);
    }
    balas(true, "Verifikasi tersimpan");
}
balas(false, "Kunjungan tidak ditemukan atau sudah diverifikasi");
