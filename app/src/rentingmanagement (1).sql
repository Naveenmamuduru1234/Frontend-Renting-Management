-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 30, 2025 at 07:44 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.1.25

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `rentingmanagement`
--

-- --------------------------------------------------------

--
-- Table structure for table `bookings`
--

CREATE TABLE `bookings` (
  `booking_id` int(11) NOT NULL,
  `equipment_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `operator_id` int(11) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `total_price` varchar(255) DEFAULT NULL,
  `booking_status` varchar(20) DEFAULT 'Pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bookings`
--

INSERT INTO `bookings` (`booking_id`, `equipment_id`, `user_id`, `operator_id`, `start_date`, `end_date`, `total_price`, `booking_status`, `created_at`) VALUES
(1, 1, 1, 1, '2025-01-10', '2025-01-12', '2500', 'Accepted', '2025-12-05 10:00:23'),
(2, 1, 1, 1, '2025-01-10', '2025-01-12', '2500', 'Pending', '2025-12-06 02:45:15');

-- --------------------------------------------------------

--
-- Table structure for table `equipments`
--

CREATE TABLE `equipments` (
  `id` int(11) NOT NULL,
  `equipment_name` varchar(100) NOT NULL,
  `specification` text DEFAULT NULL,
  `type` varchar(50) DEFAULT NULL,
  `price_per_hour` text DEFAULT NULL,
  `availability` varchar(20) DEFAULT NULL,
  `year` int(11) DEFAULT NULL,
  `model` varchar(50) DEFAULT NULL,
  `fuel_type` varchar(50) DEFAULT NULL,
  `power` varchar(50) DEFAULT NULL,
  `insurance` varchar(50) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `image` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `equipments`
--

INSERT INTO `equipments` (`id`, `equipment_name`, `specification`, `type`, `price_per_hour`, `availability`, `year`, `model`, `fuel_type`, `power`, `insurance`, `description`, `image`) VALUES
(1, 'New Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '55 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', '1764842008_9539.png'),
(3, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', ''),
(4, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', ''),
(5, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', ''),
(6, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', ''),
(7, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', '1766389867_6235.jpg'),
(8, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', '1766391246_9696.jpg'),
(9, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', '1766393562_4575.jpg'),
(10, 'rrr', 'ff', 'gv', '98', 'fffv', 88, 'vc', 'gv', 'gg', 'fcy', 'vv', '1766394421_7050.jpg'),
(11, 'ff', 'tt', 'gg', '5', 'xx', 55, 'ff', 'gg', 'c', 'cc', 'cc', '1766394657_5460.jpg'),
(12, 'ff', 'tt', 'gg', '5', 'xx', 55, 'ff', 'gg', 'c', 'cc', 'cc', '1766394662_7409.jpg'),
(13, 'rr', 'ff', 'ff', '25', 'cf', 55, 'cc', 'gg', 'gg', 'cc', 'ff', '1766394896_3088.jpg'),
(14, 'rr', 'ff', 'ff', '25', 'cf', 55, 'cc', 'gg', 'gg', 'cc', 'ff', '1766394902_7133.jpg'),
(15, 'bb', 'hhd', 'hjs', '665', 'vhs', 6465, 'hhs', 'hhs', 'bhs', 'hhs', 'hhs', '1766499416_8026.jpeg'),
(16, 'uue', 'ghshhx', 'hhx', '665', 'vbz', 667, 'hhx', 'bhz', 'gh,', 'hhx', 'bhx', '1766499451_8530.jpg'),
(17, 'uue', 'ghshhx', 'hhx', '665', 'vbz', 667, 'hhx', 'bhz', 'gh,', 'hhx', 'bhx', '1766499456_8887.jpg'),
(18, 'idhi', 'jee', 'driving', '369', 'Jai', 888, 'Adobe', 'Yahoo\n', 'ist', 'jarur', 'kaii', '1766549187_2342.jpg'),
(19, 'idhi', 'jee', 'driving', '369', 'Jai', 888, 'Adobe', 'Yahoo\n', 'ist', 'jarur', 'kaii', '1766549190_5868.jpg'),
(20, 'idhi', 'jee', 'driving', '369', 'Jai', 888, 'Adobe', 'Yahoo\n', 'ist', 'jarur', 'kaii', '1766549193_8739.jpg'),
(21, 'hhe', 'hud', 'hud', '665', 'vhd', 665, 'hhd', 'hhd', 'ghd', 'hhs', 'yur', '1766549530_8037.jpg'),
(22, 'hhd', 'hhd', 'ghe', '665', 'ghd', 654, 'vhd', 'bhe', 'vvs', 'hhs', 'hdhe', '1766564817_5702.jpg'),
(23, 'tractor ', '55 HP 2WD Hydraulic steering ', 'tractor ', '550', 'available ', 2021, 'JD-55HP ', 'diesel ', '55 HP', 'yes', 'Good condition for suitable for ploughing and harvesting ', '1766741805_3410.jpg'),
(24, 'Tractor', '55 HP, 2WD, Hydraulic steering', 'Tractor', '750', 'Available', 2021, 'JD-55HP', 'Diesel', '45 HP', 'Yes', 'Good condition, suitable for ploughing and harvesting', '1766983353_2823.jpg');

-- --------------------------------------------------------

--
-- Table structure for table `equipments_details`
--

CREATE TABLE `equipments_details` (
  `id` int(11) NOT NULL,
  `name` varchar(100) DEFAULT NULL,
  `price_per_hour` int(11) DEFAULT NULL,
  `rating` float DEFAULT NULL,
  `distance_km` float DEFAULT NULL,
  `availability` varchar(20) DEFAULT NULL,
  `power_hp` int(11) DEFAULT NULL,
  `fuel_type` varchar(50) DEFAULT NULL,
  `year` int(11) DEFAULT NULL,
  `insurance` varchar(20) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `owner_id` int(11) DEFAULT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `equipment_categories`
--

CREATE TABLE `equipment_categories` (
  `id` int(11) NOT NULL,
  `category_name` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `icon` varchar(100) DEFAULT NULL,
  `available_count` int(11) DEFAULT 0,
  `status` tinyint(4) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `equipment_insurance`
--

CREATE TABLE `equipment_insurance` (
  `id` int(11) NOT NULL,
  `equipment_id` int(11) NOT NULL,
  `insurance_company` varchar(150) NOT NULL,
  `policy_number` varchar(150) NOT NULL,
  `insurance_type` text DEFAULT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `insurance_amount` text NOT NULL,
  `damage_deductible` text DEFAULT '',
  `remarks` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `equipment_insurance`
--

INSERT INTO `equipment_insurance` (`id`, `equipment_id`, `insurance_company`, `policy_number`, `insurance_type`, `start_date`, `end_date`, `insurance_amount`, `damage_deductible`, `remarks`, `created_at`) VALUES
(1, 1, 'TATA AIG', 'TATA-AGRI-33221', 'Damage', '2025-03-15', '2026-03-15', '30000', '1500', 'Only damage coverage given', '2025-12-08 09:51:14'),
(2, 3, 'ICICI Lombard', 'IC-AG-78215', 'Third Party', '2025-02-20', '2026-02-20', '18000', '1200', 'Third party liability only', '2025-12-08 09:51:39'),
(3, 4, 'Reliance General', 'REL-AGRI-99410', 'Damage', '2025-05-10', '2026-05-10', '28000', '900', 'Covers accidental damage only', '2025-12-08 09:51:49'),
(5, 5, 'HDFC Ergo', 'HDF-AGRI-66081', 'Full Coverage', '2025-01-25', '2026-01-25', '35000', '600', 'Covers theft, fire and accident', '2025-12-09 06:45:34'),
(6, 5, 'HDFC Ergo', 'HDF-AGRI-66081', 'Full Coverage', '2025-01-25', '2026-01-25', '35000', '600', 'Covers theft, fire and accident', '2025-12-09 06:45:50');

-- --------------------------------------------------------

--
-- Table structure for table `operators`
--

CREATE TABLE `operators` (
  `operator_id` int(11) NOT NULL,
  `operator_name` varchar(100) NOT NULL,
  `experience` varchar(50) DEFAULT NULL,
  `specification` text DEFAULT NULL,
  `availability` varchar(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `operators`
--

INSERT INTO `operators` (`operator_id`, `operator_name`, `experience`, `specification`, `availability`, `created_at`) VALUES
(2, 'naveen', '2 years', 'Tractor Driver, Harvester Operator', 'Available', '2025-12-05 09:13:17'),
(3, 'naveen', '2 years', 'Tractor Driver, Harvester Operator', 'Available', '2025-12-05 09:14:51'),
(4, 'naveen', '2 years', 'Tractor Driver, Harvester Operator', 'Available', '2025-12-06 02:43:10'),
(5, 'naveen', '2 years', 'Tractor Driver, Harvester Operator', 'Available', '2025-12-06 02:43:39'),
(6, 'new operator', '2 years', 'Tractor Driver, Harvester Operator', 'Available', '2025-12-06 02:44:27'),
(7, 'naveen', '2 years', 'Tractor Driver, Harvester Operator', 'Available', '2025-12-06 03:02:35'),
(8, 'hhs', 'hhd', 'hud', 'hud', '2025-12-24 04:01:08'),
(9, 'ka', '4', 'Raja', 'mon', '2025-12-24 04:04:00'),
(10, 'hud', 'hyd', 'uue', 'hud', '2025-12-24 04:12:44'),
(11, 'jjs', 'naveen', 'hue', 'bhd', '2025-12-24 08:27:38'),
(12, 'kumar', 'gg', 'hh', 'hh', '2025-12-25 13:48:07');

-- --------------------------------------------------------

--
-- Table structure for table `ratings`
--

CREATE TABLE `ratings` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `equipment_id` int(11) NOT NULL,
  `operator_id` int(11) NOT NULL,
  `rating` int(11) NOT NULL CHECK (`rating` between 1 and 5),
  `comment` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `ratings`
--

INSERT INTO `ratings` (`id`, `user_id`, `equipment_id`, `operator_id`, `rating`, `comment`, `created_at`) VALUES
(1, 1, 2, 2, 5, '', '2025-12-06 03:37:52');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `mobile` varchar(15) NOT NULL,
  `password` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `name`, `email`, `mobile`, `password`) VALUES
(1, 'dhatchu', 'dhatchu@gmail.com', '', '678'),
(2, 'anu', 'anu@gmail.com', '', '123'),
(3, 'ak', 'qk@gmail.com', '9876543210', '123');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bookings`
--
ALTER TABLE `bookings`
  ADD PRIMARY KEY (`booking_id`);

--
-- Indexes for table `equipments`
--
ALTER TABLE `equipments`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `equipments_details`
--
ALTER TABLE `equipments_details`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `equipment_categories`
--
ALTER TABLE `equipment_categories`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `equipment_insurance`
--
ALTER TABLE `equipment_insurance`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `operators`
--
ALTER TABLE `operators`
  ADD PRIMARY KEY (`operator_id`);

--
-- Indexes for table `ratings`
--
ALTER TABLE `ratings`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bookings`
--
ALTER TABLE `bookings`
  MODIFY `booking_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `equipments`
--
ALTER TABLE `equipments`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=25;

--
-- AUTO_INCREMENT for table `equipments_details`
--
ALTER TABLE `equipments_details`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `equipment_categories`
--
ALTER TABLE `equipment_categories`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `equipment_insurance`
--
ALTER TABLE `equipment_insurance`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `operators`
--
ALTER TABLE `operators`
  MODIFY `operator_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `ratings`
--
ALTER TABLE `ratings`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
