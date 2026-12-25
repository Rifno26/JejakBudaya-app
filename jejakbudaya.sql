-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 25, 2026 at 05:04 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `jejakbudaya`
--

-- --------------------------------------------------------

--
-- Table structure for table `hasil_kuis`
--

CREATE TABLE `hasil_kuis` (
  `id_hasil` int(11) NOT NULL,
  `id_pengguna` int(11) NOT NULL,
  `skor` int(11) NOT NULL,
  `waktu_selesai` datetime NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `hasil_kuis`
--

INSERT INTO `hasil_kuis` (`id_hasil`, `id_pengguna`, `skor`, `waktu_selesai`) VALUES
(1, 4, 40, '2026-12-01 19:39:31'),
(2, 8, 40, '2026-12-21 21:58:27'),
(3, 8, 40, '2026-12-23 21:15:27'),
(4, 8, 40, '2026-12-23 21:15:50'),
(5, 8, 30, '2026-12-23 21:21:24'),
(6, 8, 101, '2026-12-23 21:30:42');

-- --------------------------------------------------------

--
-- Table structure for table `kartu_budaya`
--

CREATE TABLE `kartu_budaya` (
  `id_kartu` int(11) NOT NULL,
  `gambar` varchar(100) NOT NULL,
  `nama` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `kartu_budaya`
--

INSERT INTO `kartu_budaya` (`id_kartu`, `gambar`, `nama`) VALUES
(1, 'batik', 'Batik'),
(2, 'gudeg', 'Gudeg'),
(3, 'candi', 'Candi'),
(4, 'wayang', 'Wayang'),
(5, 'candi', 'prambanan'),
(6, 'wayang', 'apakah batik');

-- --------------------------------------------------------

--
-- Table structure for table `kunjungan`
--

CREATE TABLE `kunjungan` (
  `id_kunjungan` int(11) NOT NULL,
  `id_pengguna` int(11) NOT NULL,
  `id_lokasi` int(11) NOT NULL,
  `waktu_checkin` datetime NOT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `catatan` varchar(200) DEFAULT NULL,
  `foto_url` varchar(200) DEFAULT NULL,
  `status_verifikasi` enum('MENUNGGU','DISETUJUI','DITOLAK') NOT NULL DEFAULT 'MENUNGGU',
  `poin_diperoleh` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `kunjungan`
--

INSERT INTO `kunjungan` (`id_kunjungan`, `id_pengguna`, `id_lokasi`, `waktu_checkin`, `latitude`, `longitude`, `catatan`, `foto_url`, `status_verifikasi`, `poin_diperoleh`) VALUES
(1, 1, 1, '2026-11-28 21:37:13', -7.8053, 110.3642, 'tes', 'uploads/bukti_1_1795876633.jpg', 'DISETUJUI', 10),
(5, 4, 5, '2026-12-09 15:43:49', -7.8070229, 110.3849427, 'teknik uyey', 'uploads/bukti_4_1796805829.jpg', 'DISETUJUI', 10),
(6, 7, 5, '2026-12-16 09:58:37', -7.801498333333333, 110.3923, 'yuhuuu', 'uploads/bukti_7_1797389917.jpg', 'DITOLAK', 0),
(12, 8, 5, '2026-12-23 21:18:54', -7.8070198, 110.3849349, 'msns', 'uploads/bukti_8_1798035534.jpg', 'DISETUJUI', 10);

-- --------------------------------------------------------

--
-- Table structure for table `lokasi`
--

CREATE TABLE `lokasi` (
  `id_lokasi` int(11) NOT NULL,
  `nama` varchar(150) NOT NULL,
  `jenis` enum('DESTINASI','UMKM') NOT NULL,
  `deskripsi` text DEFAULT NULL,
  `alamat` varchar(200) DEFAULT NULL,
  `latitude` double NOT NULL,
  `longitude` double NOT NULL,
  `radius_checkin` int(11) NOT NULL DEFAULT 100
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `lokasi`
--

INSERT INTO `lokasi` (`id_lokasi`, `nama`, `jenis`, `deskripsi`, `alamat`, `latitude`, `longitude`, `radius_checkin`) VALUES
(1, 'Keraton Yogyakarta', 'DESTINASI', 'Pusat budaya Jawa.', 'Jl. Rotowijayan, Yogyakarta', -7.8053, 110.3642, 150),
(2, 'Taman Sari', 'DESTINASI', 'Bekas taman istana.', 'Patehan, Kraton, Yogyakarta', -7.81, 110.3591, 150),
(3, 'Toko Batik Contoh', 'UMKM', 'UMKM batik tulis.', 'Yogyakarta', -7.799, 110.366, 100),
(4, 'Warung Gudeg Contoh', 'UMKM', 'UMKM kuliner khas.', 'Yogyakarta', -7.793, 110.3658, 100),
(5, 'Tamansiswa', 'DESTINASI', 'Kampus Universitas Sarjanawiyata Tamansiswa, Yogyakarta.', 'Jl. Kusumanegara No. 157, Yogyakarta', -7.8015, 110.3923, 1500),
(8, 'ujicoba', 'UMKM', '', '', -7.8, 110.36, 100),
(10, 'ujicoba', 'UMKM', '', '', -7.8, 110.36, 100);

-- --------------------------------------------------------

--
-- Table structure for table `pengguna`
--

CREATE TABLE `pengguna` (
  `id_pengguna` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `peran` enum('WISATAWAN','ADMIN') NOT NULL DEFAULT 'WISATAWAN',
  `total_poin` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `pengguna`
--

INSERT INTO `pengguna` (`id_pengguna`, `nama`, `email`, `password_hash`, `peran`, `total_poin`) VALUES
(1, 'Rifno', 'rifno@gmail.com', '$2y$10$qgPxZ4vV6vRjbHJQtdB7gup5AQP/b6ejBGYPEzYD3xhWjzfyMCcvi', 'WISATAWAN', 0),
(4, 'Rifno', 'ninoarka26@gmail.com', '$2y$10$56yjbxD1gh6p4idMey9m6O4J0JzV5d/9kiDqlg67MyOdozyDtLMc.', 'ADMIN', 10),
(7, 'wisatawan', 'wisatawan@gmail.com', '$2y$10$lNy/Gq95Bf0p6D1GjWvUd.iL9gOWhHRw96w/oLirTINuui8cht4im', 'WISATAWAN', 0),
(8, 'arka', 'arka@gmail.com', '$2y$10$7xTjXfrnRQyswB9P6iOe3.8NyPiYLaQN3fNugbIGohu4EtvWI9K9e', 'WISATAWAN', 10),
(13, 'abc', 'abc@gmail.com', '$2y$10$ua3aGxsYmXm/eNECFqcfse1S3MsJ2YtYlMEfo2eJ0NgFiKSENgAFq', 'WISATAWAN', 0),
(14, 'kiwkiw', 'kiwkiw@gmail.com', '$2y$10$DGC9aXza9TiJP9wCOjTMte2L6hatDf7/cZwMz3tvOduQLmeUnhlSO', 'WISATAWAN', 0),
(15, '😜😜😜😜', 'gg@gmail.com', '$2y$10$X9qTLFIepO5/woq312x9YOwfUMlN0Nu665D6dlqutvtRafQ1VZeg.', 'WISATAWAN', 0),
(16, 'arka', 'arkaa9336@gmail.com', '$2y$10$jMe5SqD/E5BV4KRzrsNIIem3dJ00iTZFnl0XFWlfWGsU8h7nW1AmG', 'WISATAWAN', 0),
(18, 'arka', 'kiw@gmail.com', '$2y$10$wzgRDSimcXOshyrlfwHA4eoIpsMZf4pNdW3CkyFpR4kW9uwJYyO8.', 'WISATAWAN', 0),
(19, '😚😚😚😚', 'gmvbnn3@gmail.com', '$2y$10$MW6eZdFJtpH7P86djdB0yO/1fFYZiwRhnVN4sAZn50Ff7yvC6TRmu', 'WISATAWAN', 0);

-- --------------------------------------------------------

--
-- Table structure for table `produk`
--

CREATE TABLE `produk` (
  `id_produk` int(11) NOT NULL,
  `id_lokasi` int(11) NOT NULL,
  `nama_produk` varchar(100) NOT NULL,
  `harga` int(11) NOT NULL DEFAULT 0,
  `deskripsi` varchar(200) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `produk`
--

INSERT INTO `produk` (`id_produk`, `id_lokasi`, `nama_produk`, `harga`, `deskripsi`) VALUES
(1, 3, 'Kain Batik Tulis', 250000, 'Motif parang, 2 meter'),
(2, 3, 'Selendang Batik', 85000, 'Katun halus'),
(3, 4, 'Nasi Gudeg Komplit', 25000, 'Gudeg, ayam, telur, krecek'),
(4, 4, 'Gudeg Kendil (oleh-oleh)', 75000, 'Tahan 2 hari');

-- --------------------------------------------------------

--
-- Table structure for table `saran`
--

CREATE TABLE `saran` (
  `id_saran` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `pesan` varchar(500) NOT NULL,
  `tgl_kirim` datetime NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `soal_kuis`
--

CREATE TABLE `soal_kuis` (
  `id_soal` int(11) NOT NULL,
  `gambar` varchar(100) NOT NULL,
  `pertanyaan` varchar(200) NOT NULL,
  `jawaban_benar` varchar(100) NOT NULL,
  `poin` int(11) NOT NULL DEFAULT 10
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `soal_kuis`
--

INSERT INTO `soal_kuis` (`id_soal`, `gambar`, `pertanyaan`, `jawaban_benar`, `poin`) VALUES
(1, 'batik', 'Kain khas Jawa ini disebut apa?', 'batik', 10),
(2, 'gudeg', 'Makanan khas Yogyakarta dari nangka muda ini disebut apa?', 'gudeg', 10),
(3, 'candi', 'Bangunan peninggalan kuno bercorak Hindu-Buddha ini disebut apa?', 'candii', 10),
(4, 'wayang', 'Pertunjukan boneka kulit khas Jawa ini disebut apa?', 'wayang', 10),
(5, 'batik', 'Kain khas jawa', 'batik', 10),
(7, 'wayang', 'apakah batik', 'batikkk', 10);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `hasil_kuis`
--
ALTER TABLE `hasil_kuis`
  ADD PRIMARY KEY (`id_hasil`),
  ADD KEY `id_pengguna` (`id_pengguna`);

--
-- Indexes for table `kartu_budaya`
--
ALTER TABLE `kartu_budaya`
  ADD PRIMARY KEY (`id_kartu`);

--
-- Indexes for table `kunjungan`
--
ALTER TABLE `kunjungan`
  ADD PRIMARY KEY (`id_kunjungan`),
  ADD KEY `id_pengguna` (`id_pengguna`),
  ADD KEY `id_lokasi` (`id_lokasi`);

--
-- Indexes for table `lokasi`
--
ALTER TABLE `lokasi`
  ADD PRIMARY KEY (`id_lokasi`);

--
-- Indexes for table `pengguna`
--
ALTER TABLE `pengguna`
  ADD PRIMARY KEY (`id_pengguna`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `produk`
--
ALTER TABLE `produk`
  ADD PRIMARY KEY (`id_produk`),
  ADD KEY `id_lokasi` (`id_lokasi`);

--
-- Indexes for table `saran`
--
ALTER TABLE `saran`
  ADD PRIMARY KEY (`id_saran`);

--
-- Indexes for table `soal_kuis`
--
ALTER TABLE `soal_kuis`
  ADD PRIMARY KEY (`id_soal`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `hasil_kuis`
--
ALTER TABLE `hasil_kuis`
  MODIFY `id_hasil` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `kartu_budaya`
--
ALTER TABLE `kartu_budaya`
  MODIFY `id_kartu` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `kunjungan`
--
ALTER TABLE `kunjungan`
  MODIFY `id_kunjungan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `lokasi`
--
ALTER TABLE `lokasi`
  MODIFY `id_lokasi` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `pengguna`
--
ALTER TABLE `pengguna`
  MODIFY `id_pengguna` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT for table `produk`
--
ALTER TABLE `produk`
  MODIFY `id_produk` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `saran`
--
ALTER TABLE `saran`
  MODIFY `id_saran` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `soal_kuis`
--
ALTER TABLE `soal_kuis`
  MODIFY `id_soal` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `hasil_kuis`
--
ALTER TABLE `hasil_kuis`
  ADD CONSTRAINT `hasil_kuis_ibfk_1` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`);

--
-- Constraints for table `kunjungan`
--
ALTER TABLE `kunjungan`
  ADD CONSTRAINT `kunjungan_ibfk_1` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`),
  ADD CONSTRAINT `kunjungan_ibfk_2` FOREIGN KEY (`id_lokasi`) REFERENCES `lokasi` (`id_lokasi`);

--
-- Constraints for table `produk`
--
ALTER TABLE `produk`
  ADD CONSTRAINT `produk_ibfk_1` FOREIGN KEY (`id_lokasi`) REFERENCES `lokasi` (`id_lokasi`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
