<?php
require "koneksi.php";

$hasil = mysqli_query($koneksi,
    "SELECT id_soal, gambar, pertanyaan, jawaban_benar, poin FROM soal_kuis ORDER BY id_soal");
$data = [];
while ($baris = mysqli_fetch_assoc($hasil)) {
    $data[] = $baris;
}
balas(true, "OK", $data);
