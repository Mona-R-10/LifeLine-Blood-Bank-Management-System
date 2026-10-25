-- =============================================================================
-- LifeLine Blood Bank Management System - Demonstration Seed Data
-- Safe, realistic academic sample records for college project presentation
-- =============================================================================

USE `lifeline_blood_bank`;

-- -----------------------------------------------------------------------------
-- 1. Sample Donors
-- -----------------------------------------------------------------------------
INSERT INTO `donors` (`donor_id`, `full_name`, `date_of_birth`, `gender`, `blood_group`, `phone`, `email`, `address`, `city`, `last_donation_date`, `status`, `notes`) VALUES
(1, 'Aarav Sharma', '1998-05-14', 'Male', 'O+', '9876543210', 'aarav.sharma@example.com', '124 Park Avenue', 'Mumbai', '2026-09-15', 'ACTIVE', 'Regular voluntary donor. Excellent health record.'),
(2, 'Priya Patel', '2001-11-20', 'Female', 'A+', '9811223344', 'priya.patel@example.com', '45 Green Ridge Road', 'Pune', '2026-10-01', 'ACTIVE', 'College student volunteer. Donated at college camp.'),
(3, 'Rohan Verma', '1995-03-08', 'Male', 'B+', '9822334455', 'rohan.verma@example.com', '78 Lake View Flats', 'Mumbai', '2026-08-20', 'ACTIVE', 'Universal platelet donor candidate.'),
(4, 'Sneha Kulkarni', '2000-07-25', 'Female', 'AB+', '9833445566', 'sneha.kulkarni@example.com', '89 Hill Top Colony', 'Nashik', '2026-09-28', 'ACTIVE', 'Voluntary blood donor.'),
(5, 'Vikram Malhotra', '1992-12-10', 'Male', 'O-', '9844556677', 'vikram.malhotra@example.com', '210 Sunset Boulevard', 'Mumbai', '2026-10-05', 'ACTIVE', 'Universal donor (O-). Contact for emergency requisitions.'),
(6, 'Ananya Roy', '1999-09-18', 'Female', 'A-', '9855667788', 'ananya.roy@example.com', '12 Central Vista', 'Thane', '2026-07-10', 'ACTIVE', 'Registered during corporate donation drive.'),
(7, 'Karan Joshi', '1997-04-03', 'Male', 'B-', '9866778899', 'karan.joshi@example.com', '34 Civil Lines', 'Pune', '2026-08-14', 'ACTIVE', 'Eligible for donation.'),
(8, 'Meera Nair', '2002-01-30', 'Female', 'AB-', '9877889900', 'meera.nair@example.com', '56 Palm Grove', 'Mumbai', NULL, 'ACTIVE', 'Newly registered voluntary donor awaiting first donation.')
ON DUPLICATE KEY UPDATE `full_name` = VALUES(`full_name`);

-- -----------------------------------------------------------------------------
-- 2. Sample Recipients
-- -----------------------------------------------------------------------------
INSERT INTO `recipients` (`recipient_id`, `full_name`, `blood_group`, `phone`, `hospital_name`, `city`, `request_date`, `status`, `notes`) VALUES
(1, 'Devendra Mehta', 'O+', '9123456780', 'City Care Hospital', 'Mumbai', '2026-10-10', 'ACTIVE', 'Scheduled orthopedic surgical procedure.'),
(2, 'Sunita Deshmukh', 'A+', '9234567891', 'Apex Trauma Center', 'Pune', '2026-10-12', 'ACTIVE', 'Emergency trauma care unit.'),
(3, 'Rajesh Gupta', 'B+', '9345678902', 'Lifeline General Hospital', 'Mumbai', '2026-10-14', 'ACTIVE', 'Chemotherapy supportive care.'),
(4, 'Deepa Iyer', 'O-', '9456789013', 'Grace Memorial Hospital', 'Thane', '2026-10-16', 'ACTIVE', 'High-risk pediatric surgery.')
ON DUPLICATE KEY UPDATE `full_name` = VALUES(`full_name`);

-- -----------------------------------------------------------------------------
-- 3. Sample Inventory Balances
-- Set realistic starting stock counts
-- -----------------------------------------------------------------------------
UPDATE `blood_inventory` SET `available_units` = 12, `issued_units` = 4, `low_stock_threshold` = 5 WHERE `blood_group` = 'O+';
UPDATE `blood_inventory` SET `available_units` = 15, `issued_units` = 3, `low_stock_threshold` = 5 WHERE `blood_group` = 'A+';
UPDATE `blood_inventory` SET `available_units` = 8,  `issued_units` = 2, `low_stock_threshold` = 5 WHERE `blood_group` = 'B+';
UPDATE `blood_inventory` SET `available_units` = 6,  `issued_units` = 1, `low_stock_threshold` = 3 WHERE `blood_group` = 'AB+';
UPDATE `blood_inventory` SET `available_units` = 2,  `issued_units` = 1, `low_stock_threshold` = 4 WHERE `blood_group` = 'O-';
UPDATE `blood_inventory` SET `available_units` = 3,  `issued_units` = 0, `low_stock_threshold` = 4 WHERE `blood_group` = 'A-';
UPDATE `blood_inventory` SET `available_units` = 4,  `issued_units` = 0, `low_stock_threshold` = 3 WHERE `blood_group` = 'B-';
UPDATE `blood_inventory` SET `available_units` = 1,  `issued_units` = 0, `low_stock_threshold` = 2 WHERE `blood_group` = 'AB-';

-- -----------------------------------------------------------------------------
-- 4. Sample Donations History
-- -----------------------------------------------------------------------------
INSERT INTO `donations` (`donation_id`, `donor_id`, `blood_group`, `units_collected`, `donation_date`, `status`, `tested_status`, `notes`, `recorded_by`) VALUES
(1, 1, 'O+', 1, '2026-09-15', 'APPROVED', 'TESTED_SAFE', 'Standard whole blood donation of 450ml.', 'admin'),
(2, 2, 'A+', 1, '2026-10-01', 'APPROVED', 'TESTED_SAFE', 'Donated at voluntary blood drive camp.', 'admin'),
(3, 3, 'B+', 1, '2026-08-20', 'APPROVED', 'TESTED_SAFE', 'All screening parameters normal.', 'admin'),
(4, 4, 'AB+', 1, '2026-09-28', 'APPROVED', 'TESTED_SAFE', 'Healthy voluntary donation.', 'admin'),
(5, 5, 'O-', 1, '2026-10-05', 'APPROVED', 'TESTED_SAFE', 'Rare blood group collection.', 'admin'),
(6, 6, 'A-', 1, '2026-07-10', 'APPROVED', 'TESTED_SAFE', 'Corporate health initiative drive.', 'admin'),
(7, 7, 'B-', 1, '2026-08-14', 'APPROVED', 'TESTED_SAFE', 'Voluntary walk-in donor.', 'admin')
ON DUPLICATE KEY UPDATE `notes` = VALUES(`notes`);

-- -----------------------------------------------------------------------------
-- 5. Sample Blood Requests
-- -----------------------------------------------------------------------------
INSERT INTO `blood_requests` (`request_id`, `recipient_id`, `blood_group`, `units_requested`, `units_issued`, `request_date`, `priority`, `hospital_name`, `status`, `notes`, `processed_by`, `processed_date`) VALUES
(1, 1, 'O+', 2, 2, '2026-10-10', 'NORMAL', 'City Care Hospital', 'ISSUED', 'Orthopedic surgery request fulfilled.', 'admin', '2026-10-10 14:30:00'),
(2, 2, 'A+', 2, 2, '2026-10-12', 'URGENT', 'Apex Trauma Center', 'ISSUED', 'Emergency trauma requirement fulfilled.', 'admin', '2026-10-12 11:15:00'),
(3, 3, 'B+', 1, 0, '2026-10-14', 'NORMAL', 'Lifeline General Hospital', 'APPROVED', 'Approved by medical officer. Ready for dispatch.', 'admin', '2026-10-14 16:45:00'),
(4, 4, 'O-', 1, 0, '2026-10-16', 'CRITICAL', 'Grace Memorial Hospital', 'PENDING', 'Critical requirement for pediatric operation.', NULL, NULL)
ON DUPLICATE KEY UPDATE `notes` = VALUES(`notes`);

-- -----------------------------------------------------------------------------
-- 6. Sample Blood Issues
-- -----------------------------------------------------------------------------
INSERT INTO `blood_issues` (`issue_id`, `request_id`, `blood_group`, `units_issued`, `issue_date`, `issued_by`, `notes`) VALUES
(1, 1, 'O+', 2, '2026-10-10 14:30:00', 'admin', 'Dispatched to City Care Hospital Blood Bank liaison.'),
(2, 2, 'A+', 2, '2026-10-12 11:15:00', 'admin', 'Dispatched to Apex Trauma Center with cold-chain storage packaging.')
ON DUPLICATE KEY UPDATE `notes` = VALUES(`notes`);

-- -----------------------------------------------------------------------------
-- 7. Sample Stock Transactions Audit Trail
-- -----------------------------------------------------------------------------
INSERT INTO `stock_transactions` (`transaction_id`, `blood_group`, `transaction_type`, `units`, `previous_stock`, `new_stock`, `reference_id`, `reason`, `performed_by`, `created_at`) VALUES
(1, 'O+', 'DONATION', 1, 13, 14, 1, 'Voluntary donation from donor ID 1', 'admin', '2026-09-15 10:00:00'),
(2, 'O+', 'ISSUE', -2, 14, 12, 1, 'Issued blood against approved request ID 1', 'admin', '2026-10-10 14:30:00'),
(3, 'A+', 'DONATION', 1, 16, 17, 2, 'Voluntary donation from donor ID 2', 'admin', '2026-10-01 11:00:00'),
(4, 'A+', 'ISSUE', -2, 17, 15, 2, 'Issued blood against approved request ID 2', 'admin', '2026-10-12 11:15:00'),
(5, 'O-', 'ADJUSTMENT_ADD', 1, 1, 2, NULL, 'Inventory reconciliation after testing', 'admin', '2026-10-06 09:30:00')
ON DUPLICATE KEY UPDATE `reason` = VALUES(`reason`);
