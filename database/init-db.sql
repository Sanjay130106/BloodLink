-- BloodLink Database Initialization Script
-- Database: bloodlink_db
-- Run this script using MySQL Workbench, CLI, or root connection:
-- mysql -u root -p < database/init-db.sql

CREATE DATABASE IF NOT EXISTS bloodlink_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bloodlink_db;

-- Verification query
SELECT 'Database bloodlink_db initialized successfully.' AS status;
