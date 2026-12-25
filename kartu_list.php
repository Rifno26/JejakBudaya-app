<?php
// Publik: dipakai langsung oleh game Pasangkan Budaya, tanpa id_admin.
require "koneksi.php";

$hasil = mysqli_query($koneksi, "SELECT id_kartu, gambar, nama FROM kartu_budaya ORDER BY id_kartu");
$data = [];
while ($baris = mysqli_fetch_assoc($hasil)) {
    $data[] = $baris;
}
balas(true, "OK", $data);
