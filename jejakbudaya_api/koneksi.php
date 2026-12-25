<?php
header('Content-Type: application/json; charset=utf-8');
mysqli_report(MYSQLI_REPORT_OFF); // supaya error tidak merusak format JSON

// Balasan JSON seragam: selalu success, message, data
function balas($success, $message, $data = null) {
    echo json_encode(["success" => $success, "message" => $message, "data" => $data]);
    exit;
}

$koneksi = mysqli_connect("localhost", "root", "", "jejakbudaya");
if (!$koneksi) {
    balas(false, "Koneksi database gagal");
}
mysqli_set_charset($koneksi, "utf8mb4");
