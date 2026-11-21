-- db/schema.sql
CREATE DATABASE IF NOT EXISTS netdex
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE netdex;

CREATE TABLE IF NOT EXISTS users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  email         VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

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