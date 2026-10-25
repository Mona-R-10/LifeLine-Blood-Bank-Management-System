-- =============================================================================
-- LifeLine Blood Bank Management System - Database Schema
-- Compatible with MySQL 8.x and InnoDB Engine
-- =============================================================================

CREATE DATABASE IF NOT EXISTS `lifeline_blood_bank`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `lifeline_blood_bank`;

-- -----------------------------------------------------------------------------
-- 1. Table: admins
-- Stores administrative user credentials, roles, and security audit fields.
-- Passwords are encrypted using PBKDF2 with HMAC-SHA512 and unique salts.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `admins` (
    `admin_id` INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NOT NULL,
    `salt` VARCHAR(64) NOT NULL,
    `full_name` VARCHAR(100) NOT NULL,
    `email` VARCHAR(100) NOT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_admin_username` (`username`),
    INDEX `idx_admin_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 2. Table: donors
-- Stores voluntary blood donor demographic, contact, and blood group details.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `donors` (
    `donor_id` INT AUTO_INCREMENT PRIMARY KEY,
    `full_name` VARCHAR(100) NOT NULL,
    `date_of_birth` DATE NOT NULL,
    `gender` VARCHAR(10) NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `phone` VARCHAR(20) NOT NULL,
    `email` VARCHAR(100),
    `address` VARCHAR(255),
    `city` VARCHAR(50) NOT NULL,
    `last_donation_date` DATE NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    `notes` TEXT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_donor_blood_group` (`blood_group`),
    INDEX `idx_donor_phone` (`phone`),
    INDEX `idx_donor_status` (`status`),
    INDEX `idx_donor_city` (`city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 3. Table: recipients
-- Stores patient/recipient records requiring blood transfusions.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `recipients` (
    `recipient_id` INT AUTO_INCREMENT PRIMARY KEY,
    `full_name` VARCHAR(100) NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `phone` VARCHAR(20) NOT NULL,
    `hospital_name` VARCHAR(150),
    `city` VARCHAR(50) NOT NULL,
    `request_date` DATE NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    `notes` TEXT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_recipient_blood_group` (`blood_group`),
    INDEX `idx_recipient_phone` (`phone`),
    INDEX `idx_recipient_city` (`city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 4. Table: blood_inventory
-- Maintains real-time available, reserved, and issued blood units per blood group.
-- All 8 blood groups must be present. Check constraints enforce non-negative stock.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `blood_inventory` (
    `blood_group` VARCHAR(5) PRIMARY KEY,
    `available_units` INT NOT NULL DEFAULT 0,
    `reserved_units` INT NOT NULL DEFAULT 0,
    `issued_units` INT NOT NULL DEFAULT 0,
    `low_stock_threshold` INT NOT NULL DEFAULT 5,
    `last_updated` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `chk_available_non_negative` CHECK (`available_units` >= 0),
    CONSTRAINT `chk_reserved_non_negative` CHECK (`reserved_units` >= 0),
    CONSTRAINT `chk_issued_non_negative` CHECK (`issued_units` >= 0),
    CONSTRAINT `chk_threshold_non_negative` CHECK (`low_stock_threshold` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 5. Table: donations
-- Records voluntary blood donation collections from registered donors.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `donations` (
    `donation_id` INT AUTO_INCREMENT PRIMARY KEY,
    `donor_id` INT NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `units_collected` INT NOT NULL DEFAULT 1,
    `donation_date` DATE NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    `tested_status` VARCHAR(30) DEFAULT 'TESTED_SAFE',
    `notes` TEXT NULL,
    `recorded_by` VARCHAR(50) NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_donation_donor` FOREIGN KEY (`donor_id`) REFERENCES `donors`(`donor_id`) ON DELETE CASCADE,
    CONSTRAINT `chk_units_collected_pos` CHECK (`units_collected` > 0),
    INDEX `idx_donation_date` (`donation_date`),
    INDEX `idx_donation_blood_group` (`blood_group`),
    INDEX `idx_donation_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 6. Table: blood_requests
-- Tracks blood requests raised for patients/recipients and hospitals.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `blood_requests` (
    `request_id` INT AUTO_INCREMENT PRIMARY KEY,
    `recipient_id` INT NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `units_requested` INT NOT NULL,
    `units_issued` INT NOT NULL DEFAULT 0,
    `request_date` DATE NOT NULL,
    `priority` VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    `hospital_name` VARCHAR(150),
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    `notes` TEXT NULL,
    `processed_by` VARCHAR(50) NULL,
    `processed_date` TIMESTAMP NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_request_recipient` FOREIGN KEY (`recipient_id`) REFERENCES `recipients`(`recipient_id`) ON DELETE CASCADE,
    CONSTRAINT `chk_units_requested_pos` CHECK (`units_requested` > 0),
    CONSTRAINT `chk_units_issued_non_neg` CHECK (`units_issued` >= 0),
    INDEX `idx_request_status` (`status`),
    INDEX `idx_request_priority` (`priority`),
    INDEX `idx_request_blood_group` (`blood_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 7. Table: blood_issues
-- Records units dispatched/issued against approved blood requests.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `blood_issues` (
    `issue_id` INT AUTO_INCREMENT PRIMARY KEY,
    `request_id` INT NOT NULL,
    `blood_group` VARCHAR(5) NOT NULL,
    `units_issued` INT NOT NULL,
    `issue_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `issued_by` VARCHAR(50) NOT NULL,
    `notes` TEXT NULL,
    CONSTRAINT `fk_issue_request` FOREIGN KEY (`request_id`) REFERENCES `blood_requests`(`request_id`) ON DELETE CASCADE,
    CONSTRAINT `chk_units_issued_pos` CHECK (`units_issued` > 0),
    INDEX `idx_issue_date` (`issue_date`),
    INDEX `idx_issue_blood_group` (`blood_group`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- 8. Table: stock_transactions
-- Complete audit trail for every inventory addition, deduction, or manual adjustment.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `stock_transactions` (
    `transaction_id` INT AUTO_INCREMENT PRIMARY KEY,
    `blood_group` VARCHAR(5) NOT NULL,
    `transaction_type` VARCHAR(30) NOT NULL,
    `units` INT NOT NULL,
    `previous_stock` INT NOT NULL,
    `new_stock` INT NOT NULL,
    `reference_id` INT NULL,
    `reason` VARCHAR(255) NOT NULL,
    `performed_by` VARCHAR(50) NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_trans_blood_group` (`blood_group`),
    INDEX `idx_trans_type` (`transaction_type`),
    INDEX `idx_trans_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------------------------
-- Initialize all 8 blood groups in inventory with 0 units
-- -----------------------------------------------------------------------------
INSERT INTO `blood_inventory` (`blood_group`, `available_units`, `reserved_units`, `issued_units`, `low_stock_threshold`)
VALUES
    ('A+', 0, 0, 0, 5),
    ('A-', 0, 0, 0, 5),
    ('B+', 0, 0, 0, 5),
    ('B-', 0, 0, 0, 5),
    ('AB+', 0, 0, 0, 5),
    ('AB-', 0, 0, 0, 5),
    ('O+', 0, 0, 0, 5),
    ('O-', 0, 0, 0, 5)
ON DUPLICATE KEY UPDATE `blood_group` = `blood_group`;

-- -----------------------------------------------------------------------------
-- Default Initial Administrator (Demo Account for College Presentation)
-- Username: admin
-- Password: Admin@123
-- Stored with PBKDF2 HMAC-SHA512 + 16-byte random salt
-- -----------------------------------------------------------------------------
INSERT INTO `admins` (`username`, `password_hash`, `salt`, `full_name`, `email`, `role`, `status`)
VALUES (
    'admin',
    '153debed432b305a1ba3295ebcb731fa19c70f5cb78db3bd929cbc79158f080b',
    '79f7536a9289e746df83c7ebc67b0b90',
    'System Administrator',
    'admin@lifeline.org',
    'ADMIN',
    'ACTIVE'
)
ON DUPLICATE KEY UPDATE `username` = `username`;
