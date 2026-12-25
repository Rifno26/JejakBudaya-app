<?php
require "koneksi.php";

$hasil = mysqli_query($koneksi,
    "SELECT id_lokasi, nama, jenis, deskripsi, alamat, latitude, longitude, radius_checkin
     FROM lokasi ORDER BY nama");
$data = [];
while ($baris = mysqli_fetch_assoc($hasil)) {
    $data[] = $baris;
}
balas(true, "OK", $data);
