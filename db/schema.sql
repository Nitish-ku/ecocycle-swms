-- =====================================================================
-- EcoCycle: Smart Waste Management System
-- MySQL schema — run this in MySQL Workbench (or `mysql -u root -p < schema.sql`)
-- before launching the Java application.
-- =====================================================================

DROP DATABASE IF EXISTS ecocycle_db;
CREATE DATABASE ecocycle_db CHARACTER SET utf8mb4;
USE ecocycle_db;

-- ---------------------------------------------------------------------
-- users: both citizens and the admin live in one table, distinguished
-- by role. Keeps auth logic simple (one login screen, one query).
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(64)  NOT NULL,          -- SHA-256 hex digest
    phone       VARCHAR(15),
    address     VARCHAR(255),
    role        ENUM('CITIZEN', 'ADMIN') NOT NULL DEFAULT 'CITIZEN',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- bins: municipal waste bins tracked across the locality.
-- ---------------------------------------------------------------------
CREATE TABLE bins (
    bin_id          INT AUTO_INCREMENT PRIMARY KEY,
    location        VARCHAR(150) NOT NULL,
    area            VARCHAR(100) NOT NULL,
    capacity_liters INT NOT NULL DEFAULT 100,
    status          ENUM('OK', 'FULL', 'DAMAGED') NOT NULL DEFAULT 'OK',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- trucks: collection fleet.
-- ---------------------------------------------------------------------
CREATE TABLE trucks (
    truck_id      INT AUTO_INCREMENT PRIMARY KEY,
    plate_number  VARCHAR(20) NOT NULL UNIQUE,
    driver_name   VARCHAR(100) NOT NULL,
    capacity_kg   INT NOT NULL DEFAULT 1000,
    status        ENUM('AVAILABLE', 'ON_ROUTE', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- pickup_requests: citizen-initiated waste collection requests.
-- ---------------------------------------------------------------------
CREATE TABLE pickup_requests (
    request_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    address         VARCHAR(255) NOT NULL,
    waste_type      ENUM('GENERAL', 'RECYCLABLE', 'ORGANIC', 'HAZARDOUS') NOT NULL DEFAULT 'GENERAL',
    preferred_date  DATE NOT NULL,
    status          ENUM('PENDING', 'ASSIGNED', 'COLLECTED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    truck_id        INT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pickup_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_pickup_truck FOREIGN KEY (truck_id) REFERENCES trucks(truck_id) ON DELETE SET NULL
);

-- ---------------------------------------------------------------------
-- complaints: citizen-reported bin issues.
-- ---------------------------------------------------------------------
CREATE TABLE complaints (
    complaint_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    bin_id        INT NULL,
    description   VARCHAR(500) NOT NULL,
    status        ENUM('OPEN', 'IN_PROGRESS', 'RESOLVED') NOT NULL DEFAULT 'OPEN',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_complaint_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_complaint_bin  FOREIGN KEY (bin_id)  REFERENCES bins(bin_id)   ON DELETE SET NULL
);

-- ---------------------------------------------------------------------
-- Seed data
-- ---------------------------------------------------------------------

-- Default admin login: admin@ecocycle.com / admin123
-- (password column stores SHA-256("admin123"))
INSERT INTO users (name, email, password, phone, address, role) VALUES
('System Admin', 'admin@ecocycle.com',
 '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
 '9999999999', 'Municipal Office', 'ADMIN');

-- A couple of sample bins and trucks so the admin screens aren't empty on first run.
INSERT INTO bins (location, area, capacity_liters, status) VALUES
('Near City Park Gate 2', 'Sector 5', 240, 'OK'),
('Malviya Nagar Market', 'Malviya Nagar', 360, 'FULL'),
('Vaishali Nagar Circle', 'Vaishali Nagar', 240, 'OK');

INSERT INTO trucks (plate_number, driver_name, capacity_kg, status) VALUES
('RJ14-GA-1234', 'Ramesh Yadav', 2000, 'AVAILABLE'),
('RJ14-GA-5678', 'Suresh Kumar', 1500, 'AVAILABLE');
