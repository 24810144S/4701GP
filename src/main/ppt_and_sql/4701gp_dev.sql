-- phpMyAdmin SQL Dump
-- version 5.2.3deb1
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 05, 2026 at 12:27 PM
-- Server version: 8.4.13-0ubuntu0.26.04.2
-- PHP Version: 8.5.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `4701gp_dev`
--

-- --------------------------------------------------------

--
-- Table structure for table `accounts`
--

CREATE TABLE `accounts` (
  `id` bigint NOT NULL,
  `email` varchar(254) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `full_name` varchar(100) DEFAULT NULL,
  `hkid` varchar(20) DEFAULT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `verification_code_hash` varchar(255) DEFAULT NULL
) ;

--
-- Dumping data for table `accounts`
--

INSERT INTO `accounts` (`id`, `email`, `password_hash`, `role`, `full_name`, `hkid`, `phone`, `verified_at`, `verification_code_hash`) VALUES
(1, '24810144s@common.cpce-polyu.edu.hk', '$2b$12$rJ/Mzc.Ov9MwMHzfYVqPaegZLoXDMTupKItfD2BVhPOI6ovdDNX/G', 'ADMIN', NULL, NULL, NULL, NULL, NULL),
(2, 'admin@cis.example', '$2a$10$ljW/FmD9niG2fKpL2id5v.BQdnrKpkNO43ZL5SaZ6rlQFvRC6LKnq', 'ADMIN', NULL, NULL, NULL, NULL, NULL),
(3, '123@123.123', '$2a$10$EOZYjXIeJEAhi7jdwhRsOu2QP4792Ihtg/Z4KSAVvL2vLScG/1rCO', 'MEMBER', 'tester1', 'A1234567', '12312312', '2026-11-28 17:33:00', NULL),
(4, '234@234.234', '$2a$10$NPcre8lIi3.AY8fvKgDpLuqIvo0Y55HHSCVugNjLWAqP.KnrzeKfS', 'MEMBER', 'Chan Tai Man', 'A1234567', '12312312', '2026-11-28 17:47:44', NULL),
(5, '345@345.345', '$2a$10$ZOP8EzL33.j9MUHtQB3p0O84OVqtYWM20URXtxg21S3/dOOJnU6d6', 'MEMBER', 'zxcv', 'A1234567', '12312312', '2026-11-28 18:13:29', NULL),
(6, '1@1.1', '$2a$10$bzGCrOsqo.OoNQVSt0klduDzvFLichp8HoXHHuSzmlOonwxqka4Ne', 'MEMBER', '123', 'A123456(A)', '12312312', '2026-11-28 18:46:19', NULL),
(7, '2@1.1', '$2a$10$pbnWH9RAwGQdf3izxiuaQOhUrEcOqQ2hpgtxSbQZYvRxlGsTadVre', 'MEMBER', 'lol', 'X211111(A)', '23423423', '2026-11-28 21:13:27', NULL),
(14, 'tommycheng51@gmail.com', '$2a$10$YvK3MHdOPLaxGn3KblFE8OIl/f84ZnW0w3vZeMbveIfMLMAx6JnkK', 'MEMBER', 'Tommy Cheng', 'K972797(3)', '54438683', '2026-12-01 21:43:43', NULL),
(25, 'tsuntoxiao@gmail.com', '$2a$10$.jCnKHgsidIzM2LwL2HAV.vIDdHHg/hXu3iGN1kzGE1o//.aA5k7S', 'MEMBER', 'XXT098', 'A454556(7)', '21312999', '2026-12-04 14:43:53', NULL),
(26, 'mrf94on92@gmail.com', '$2a$10$17M8KaDPvx7xofvNzaak9.lsz.DTwYOzaOB4Jvd4uxmw5PLEntVtG', 'MEMBER', 'Fxxx Cxxx Hyw', 'C987654(A)', '12341111', '2026-12-04 17:37:05', NULL),
(27, 'briansheung@gmail.com', '$2a$10$C65lmFZrceaFjqJ83V.8mexppRAlw7imbR1ZeezX0pySVFGS9CY2.', 'MEMBER', 'Sheung Chan Po', 'R111333(8)', '98657888', '2026-12-04 19:25:37', NULL),
(28, 'lung524@outlook.com', '$2a$10$SFL30op/nbHbUr3fsS3NOO.P.0bjlIM7i9AmAWnfZya6PCRP.0saq', 'MEMBER', 'Hiu lung Tsai', 'A123456(8)', '93805619', '2026-12-04 19:36:18', NULL),
(29, 'mrf94on96@gmail.com', '$2a$10$wCTnsmjLA6aBinUz.OkVw.vcRqujWotwyopJRioJJPqX7RTHmxr3S', 'MEMBER', 'Fung Chun Him123', 'A111111(A)', '43212342', '2026-12-04 22:01:52', NULL),
(30, '24804807s@common.cpce-polyu.edu.hk', '$2a$10$zZ8cKYSp6TTvFGCq.urbtut4j86dIm75QA3AYtdvAHr3K2sGcdFIK', 'MEMBER', 'Demo Chan Update', 'A114514(A)', '91919810', '2026-12-05 13:53:15', NULL),
(31, '3@1.1', '$2a$10$oG46s/Cx9Du9411OXswRUOVBT39L36POXaO6FNKjU5CVo/BuJC6/q', 'MEMBER', 'Chan Tai Man', 'A123456(0)', '12312312', NULL, '$2a$10$q2NdqKHP13Qz3rA.W/BsJuEdxBKqojXqUku21AbD3uRmaabWhPore'),
(32, 'mmcfacelift@gmail.com', '$2a$10$mPSDAWoNOVpQuVb5m.zSf.VWxq2jgOt0bUEfokO0Gub1TJxImY1r6', 'MEMBER', 'Demo123', 'A222222(A)', '12333333', NULL, '$2a$10$dovwg5tGeIYqWbjqxxTp9eaQ45m8On/nKFBRXGtHKrvYYSTmWlGO.');

-- --------------------------------------------------------

--
-- Table structure for table `applications`
--

CREATE TABLE `applications` (
  `id` bigint NOT NULL,
  `member_id` bigint NOT NULL,
  `programme_level_id` bigint NOT NULL,
  `submitted_at` datetime NOT NULL,
  `decision` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `published_at` datetime DEFAULT NULL,
  `offer_response` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL,
  `responded_at` datetime DEFAULT NULL
) ;

--
-- Dumping data for table `applications`
--

INSERT INTO `applications` (`id`, `member_id`, `programme_level_id`, `submitted_at`, `decision`, `published_at`, `offer_response`, `responded_at`) VALUES
(1, 3, 1, '2026-11-28 09:38:54', 'SUCCESS', '2026-12-04 19:35:21', NULL, NULL),
(2, 4, 1, '2026-11-28 09:51:17', 'SUCCESS', '2026-12-04 14:11:58', NULL, NULL),
(3, 25, 1, '2026-12-04 15:12:25', 'SUCCESS', '2026-12-04 21:14:25', 'ACCEPTED', '2026-12-04 21:14:53'),
(4, 14, 5, '2026-12-04 15:26:26', 'SUCCESS', '2026-12-04 17:38:20', 'ACCEPTED', '2026-12-04 15:48:08'),
(5, 26, 2, '2026-12-04 17:45:44', 'WAIT', '2026-12-04 18:17:40', 'ACCEPTED', '2026-12-04 17:47:55'),
(6, 26, 12, '2026-12-04 18:22:17', 'SUCCESS', '2026-12-04 18:25:23', 'ACCEPTED', '2026-12-04 18:23:10'),
(7, 27, 10, '2026-12-04 19:27:55', 'SUCCESS', '2026-12-05 10:01:12', NULL, NULL),
(8, 27, 15, '2026-12-04 19:29:46', 'SUCCESS', '2026-12-04 19:30:40', NULL, NULL),
(9, 28, 10, '2026-12-04 19:36:33', 'SUCCESS', '2026-12-05 10:01:12', NULL, NULL),
(10, 14, 13, '2026-12-04 20:49:55', 'SUCCESS', '2026-12-04 20:51:38', 'ACCEPTED', '2026-12-04 20:51:56'),
(11, 28, 8, '2026-12-04 21:54:53', 'SUCCESS', '2026-12-04 21:58:03', 'ACCEPTED', '2026-12-04 23:50:44'),
(12, 25, 8, '2026-12-04 22:10:09', 'SUCCESS', '2026-12-04 22:13:07', 'DECLINED', '2026-12-04 23:02:16'),
(13, 25, 15, '2026-12-04 22:54:14', 'SUCCESS', '2026-12-04 22:55:32', 'ACCEPTED', '2026-12-04 23:00:53'),
(14, 28, 22, '2026-12-04 23:50:53', NULL, NULL, NULL, NULL),
(15, 28, 1, '2026-12-04 23:52:41', NULL, NULL, NULL, NULL),
(16, 28, 2, '2026-12-04 23:53:55', NULL, NULL, NULL, NULL),
(18, 26, 12, '2026-12-04 18:22:17', 'SUCCESS', '2026-12-04 18:25:23', 'ACCEPTED', '2026-12-04 18:23:10'),
(19, 28, 12, '2026-12-05 11:15:56', 'SUCCESS', '2026-12-05 14:03:51', NULL, NULL),
(20, 25, 7, '2026-12-05 13:20:27', 'SUCCESS', '2026-12-05 18:06:01', NULL, NULL),
(21, 28, 11, '2026-12-05 13:35:24', 'FAIL', '2026-12-05 14:03:40', NULL, NULL),
(22, 25, 2, '2026-12-05 18:08:48', 'SUCCESS', '2026-12-05 18:09:15', 'ACCEPTED', '2026-12-05 18:09:34'),
(23, 27, 11, '2026-12-05 18:51:08', 'SUCCESS', '2026-12-05 18:51:36', NULL, NULL),
(24, 27, 20, '2026-12-05 19:09:46', 'SUCCESS', '2026-12-05 19:10:16', NULL, NULL),
(25, 28, 26, '2026-12-05 19:48:09', NULL, NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `programmes`
--

CREATE TABLE `programmes` (
  `id` bigint NOT NULL,
  `name` varchar(100) NOT NULL,
  `application_deadline` datetime NOT NULL COMMENT 'Hong Kong local time'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `programmes`
--

INSERT INTO `programmes` (`id`, `name`, `application_deadline`) VALUES
(1, 'CIS Demo Programme', '2027-11-25 14:20:08'),
(2, 'HKDSE Programme', '2026-12-15 23:59:00'),
(3, 'IB Programme', '2025-12-17 23:59:00');

-- --------------------------------------------------------

--
-- Table structure for table `programme_levels`
--

CREATE TABLE `programme_levels` (
  `id` bigint NOT NULL,
  `programme_id` bigint NOT NULL,
  `level` tinyint NOT NULL,
  `seat_limit` int NOT NULL
) ;

--
-- Dumping data for table `programme_levels`
--

INSERT INTO `programme_levels` (`id`, `programme_id`, `level`, `seat_limit`) VALUES
(1, 1, 1, 30),
(2, 1, 2, 30),
(5, 1, 5, 30),
(7, 2, 1, 30),
(8, 2, 2, 30),
(10, 2, 4, 30),
(11, 2, 5, 30),
(12, 2, 6, 30),
(13, 3, 1, 30),
(14, 3, 2, 30),
(15, 3, 3, 30),
(16, 3, 4, 30),
(17, 3, 5, 30),
(18, 3, 6, 30),
(20, 1, 6, 30),
(22, 1, 3, 30),
(26, 1, 4, 30);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `accounts`
--
ALTER TABLE `accounts`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_accounts_email` (`email`);

--
-- Indexes for table `applications`
--
ALTER TABLE `applications`
  ADD PRIMARY KEY (`id`),
  ADD KEY `ix_applications_member` (`member_id`),
  ADD KEY `ix_applications_level_decision` (`programme_level_id`,`decision`);

--
-- Indexes for table `programmes`
--
ALTER TABLE `programmes`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `programme_levels`
--
ALTER TABLE `programme_levels`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_programme_levels_programme_level` (`programme_id`,`level`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `accounts`
--
ALTER TABLE `accounts`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `applications`
--
ALTER TABLE `applications`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `programmes`
--
ALTER TABLE `programmes`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `programme_levels`
--
ALTER TABLE `programme_levels`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `applications`
--
ALTER TABLE `applications`
  ADD CONSTRAINT `fk_applications_member` FOREIGN KEY (`member_id`) REFERENCES `accounts` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  ADD CONSTRAINT `fk_applications_programme_level` FOREIGN KEY (`programme_level_id`) REFERENCES `programme_levels` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;

--
-- Constraints for table `programme_levels`
--
ALTER TABLE `programme_levels`
  ADD CONSTRAINT `fk_programme_levels_programme` FOREIGN KEY (`programme_id`) REFERENCES `programmes` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
