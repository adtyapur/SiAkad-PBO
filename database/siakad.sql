-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:4306
-- Generation Time: Dec 17, 2026 at 12:38 AM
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
-- Database: `siakad`
--

-- --------------------------------------------------------

--
-- Table structure for table `akun`
--

CREATE TABLE `akun` (
  `id` bigint(20) NOT NULL,
  `profil_id` varchar(48) NOT NULL,
  `sandi_hash` varchar(250) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `akun`
--

INSERT INTO `akun` (`id`, `profil_id`, `sandi_hash`) VALUES
(1, 'P-AWAL', '600000:FZQ4XQvVa7H0u+cxEHxRcQ==:ZWMdE9Dkixk1reUd67KE3pD0tLYZBJ/eETESWv3j1ms='),
(2, 'MHS001', '600000:P1gQMHe6PKb4jgNw9Sdp1A==:RK1UrYOM3jjYa/gHxSDW9w4SY3+5vT7gpElXMiVh5wg='),
(3, 'DSN001', '600000:ZJXWn5toivE4vOhL/sbsGQ==:ANSqBSz4I8yR0GEdSuXwe18q6Y7qn2l2nep3knxE6t8=');

-- --------------------------------------------------------

--
-- Table structure for table `kode_aktivasi`
--

CREATE TABLE `kode_aktivasi` (
  `profil_id` varchar(48) NOT NULL,
  `kode_hash` char(64) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `krs`
--

CREATE TABLE `krs` (
  `id` bigint(20) NOT NULL,
  `mahasiswa_id` varchar(48) NOT NULL,
  `semester` varchar(48) NOT NULL,
  `terkunci` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `krs`
--

INSERT INTO `krs` (`id`, `mahasiswa_id`, `semester`, `terkunci`) VALUES
(1, 'MHS001', '2026', 1),
(2, 'MHS001', '2026/2027', 1);

-- --------------------------------------------------------

--
-- Table structure for table `krs_item`
--

CREATE TABLE `krs_item` (
  `krs_id` bigint(20) NOT NULL,
  `kode_mk` varchar(48) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `krs_item`
--

INSERT INTO `krs_item` (`krs_id`, `kode_mk`) VALUES
(1, 'DS101'),
(2, 'DS101');

-- --------------------------------------------------------

--
-- Table structure for table `mata_kuliah`
--

CREATE TABLE `mata_kuliah` (
  `kode` varchar(48) NOT NULL,
  `nama` varchar(120) NOT NULL,
  `sks` int(11) NOT NULL CHECK (`sks` > 0),
  `dosen_id` varchar(48) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `mata_kuliah`
--

INSERT INTO `mata_kuliah` (`kode`, `nama`, `sks`, `dosen_id`) VALUES
('DS101', 'Pengantar Sains Data', 3, 'DSN001');

-- --------------------------------------------------------

--
-- Table structure for table `nilai`
--

CREATE TABLE `nilai` (
  `krs_id` bigint(20) NOT NULL,
  `kode_mk` varchar(48) NOT NULL,
  `angka` double NOT NULL CHECK (`angka` between 0 and 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `nilai`
--

INSERT INTO `nilai` (`krs_id`, `kode_mk`, `angka`) VALUES
(1, 'DS101', 100),
(2, 'DS101', 100);

-- --------------------------------------------------------

--
-- Table structure for table `profil`
--

CREATE TABLE `profil` (
  `id` varchar(48) NOT NULL,
  `nama` varchar(120) NOT NULL,
  `email` varchar(190) NOT NULL,
  `peran` enum('MAHASISWA','DOSEN','PENGURUS_AKADEMIK') NOT NULL,
  `nomor` varchar(48) NOT NULL,
  `prodi` varchar(120) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `profil`
--

INSERT INTO `profil` (`id`, `nama`, `email`, `peran`, `nomor`, `prodi`) VALUES
('DSN001', 'Jondri', 'jondri@siakad.test', 'DOSEN', '0012345678', NULL),
('MHS001', 'Aditya Purnama', 'adityapurnama@siakad.test', 'MAHASISWA', '120000001', 'Sains Data'),
('P-AWAL', 'Pengurus Awal', 'pengurus@siakad.test', 'PENGURUS_AKADEMIK', 'PET-AWAL', NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `akun`
--
ALTER TABLE `akun`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `profil_id` (`profil_id`);

--
-- Indexes for table `kode_aktivasi`
--
ALTER TABLE `kode_aktivasi`
  ADD PRIMARY KEY (`profil_id`),
  ADD UNIQUE KEY `kode_hash` (`kode_hash`);

--
-- Indexes for table `krs`
--
ALTER TABLE `krs`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `krs_semester` (`mahasiswa_id`,`semester`);

--
-- Indexes for table `krs_item`
--
ALTER TABLE `krs_item`
  ADD PRIMARY KEY (`krs_id`,`kode_mk`),
  ADD KEY `kode_mk` (`kode_mk`);

--
-- Indexes for table `mata_kuliah`
--
ALTER TABLE `mata_kuliah`
  ADD PRIMARY KEY (`kode`),
  ADD KEY `dosen_id` (`dosen_id`);

--
-- Indexes for table `nilai`
--
ALTER TABLE `nilai`
  ADD PRIMARY KEY (`krs_id`,`kode_mk`);

--
-- Indexes for table `profil`
--
ALTER TABLE `profil`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `profil_nomor` (`peran`,`nomor`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `akun`
--
ALTER TABLE `akun`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `krs`
--
ALTER TABLE `krs`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `akun`
--
ALTER TABLE `akun`
  ADD CONSTRAINT `akun_ibfk_1` FOREIGN KEY (`profil_id`) REFERENCES `profil` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `kode_aktivasi`
--
ALTER TABLE `kode_aktivasi`
  ADD CONSTRAINT `kode_aktivasi_ibfk_1` FOREIGN KEY (`profil_id`) REFERENCES `profil` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `krs`
--
ALTER TABLE `krs`
  ADD CONSTRAINT `krs_ibfk_1` FOREIGN KEY (`mahasiswa_id`) REFERENCES `profil` (`id`);

--
-- Constraints for table `krs_item`
--
ALTER TABLE `krs_item`
  ADD CONSTRAINT `krs_item_ibfk_1` FOREIGN KEY (`krs_id`) REFERENCES `krs` (`id`),
  ADD CONSTRAINT `krs_item_ibfk_2` FOREIGN KEY (`kode_mk`) REFERENCES `mata_kuliah` (`kode`);

--
-- Constraints for table `mata_kuliah`
--
ALTER TABLE `mata_kuliah`
  ADD CONSTRAINT `mata_kuliah_ibfk_1` FOREIGN KEY (`dosen_id`) REFERENCES `profil` (`id`);

--
-- Constraints for table `nilai`
--
ALTER TABLE `nilai`
  ADD CONSTRAINT `nilai_ibfk_1` FOREIGN KEY (`krs_id`,`kode_mk`) REFERENCES `krs_item` (`krs_id`, `kode_mk`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
