-- db/schema.sql
-- Creates the netdex database and its tables. Safe to run twice (IF NOT EXISTS).
-- Run it in DBeaver: open the file, then Alt+X (run the whole script).

-- utf8mb4: stores every Unicode character (Arabic, accents, emoji).
-- utf8mb4_unicode_ci: how text is compared; "ci" = case-insensitive ("Router" = "router").
CREATE DATABASE IF NOT EXISTS netdex
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE netdex;

-- Accounts. password_hash holds a BCrypt hash (60 characters), never the password itself.
-- UNIQUE on username and email: MySQL itself refuses duplicates, even if the Java code had a bug.
CREATE TABLE IF NOT EXISTS users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  email         VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- The network inventory. Each column type is one of the "many data types" of the device form:
--   VARCHAR (text), ENUM (choice list), INT (number), DATE (dates), TEXT (long text),
--   ip_address VARCHAR(45) (longest IPv6 text), mac_address CHAR(17) (always AA:BB:CC:DD:EE:FF).
-- Columns without NOT NULL are optional. The INDEX on ip_address makes searches by IP fast;
-- UNIQUE columns (mac_address) get an index automatically.
CREATE TABLE IF NOT EXISTS devices (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  name            VARCHAR(100) NOT NULL,
  device_type     ENUM('ROUTER','SWITCH','FIREWALL','SERVER','ACCESS_POINT','OTHER') NOT NULL,
  ip_address      VARCHAR(45)  NOT NULL,
  mac_address     CHAR(17)     NOT NULL UNIQUE,
  vendor          VARCHAR(100),
  serial_number   VARCHAR(60),
  location        VARCHAR(100),
  port_count      INT,
  status          ENUM('ACTIVE','INACTIVE','MAINTENANCE') NOT NULL DEFAULT 'ACTIVE',
  purchase_date   DATE,
  warranty_expiry DATE,
  contact_email   VARCHAR(120),
  notes           TEXT,
  created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_devices_ip (ip_address)
);