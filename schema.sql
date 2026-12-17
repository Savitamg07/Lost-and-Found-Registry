-- ============================================================
-- Lost and Found Registry - MySQL Database Schema
-- Database: lost_found_registry
-- Tables: users, lost_items, found_items, claims
-- ============================================================

CREATE DATABASE IF NOT EXISTS lost_found_registry
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE lost_found_registry;

-- 1. Users Table (Supports both USER and ADMIN roles)
CREATE TABLE IF NOT EXISTS users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    phone      VARCHAR(20)  NULL,
    student_id VARCHAR(50)  NULL,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Lost Items Table
CREATE TABLE IF NOT EXISTS lost_items (
    lost_id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT          NOT NULL,
    item_name       VARCHAR(150) NOT NULL,
    category        VARCHAR(80)  NOT NULL,
    description     TEXT         NOT NULL,
    date_lost       DATE         NOT NULL,
    location_lost   VARCHAR(150) NULL,
    image_path      VARCHAR(255) NULL,
    contact_details VARCHAR(150) NOT NULL,
    status          ENUM('Lost', 'Found', 'Closed') NOT NULL DEFAULT 'Lost',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lost_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- 3. Found Items Table
CREATE TABLE IF NOT EXISTS found_items (
    found_id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT          NOT NULL,
    item_name       VARCHAR(150) NOT NULL,
    category        VARCHAR(80)  NOT NULL,
    description     TEXT         NOT NULL,
    date_found      DATE         NOT NULL,
    location_found  VARCHAR(150) NOT NULL,
    image_path      VARCHAR(255) NULL,
    contact_details VARCHAR(150) NOT NULL,
    status          ENUM('Available', 'Claimed', 'Returned') NOT NULL DEFAULT 'Available',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_found_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- 4. Claims Table
CREATE TABLE IF NOT EXISTS claims (
    claim_id               INT AUTO_INCREMENT PRIMARY KEY,
    found_id               INT  NOT NULL,
    claimant_id            INT  NOT NULL,
    ownership_description  TEXT NOT NULL,
    additional_information TEXT NULL,
    claim_status           ENUM('Pending', 'Approved', 'Rejected', 'Returned') NOT NULL DEFAULT 'Pending',
    created_at             TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_claim_found_item
        FOREIGN KEY (found_id) REFERENCES found_items(found_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_claim_user
        FOREIGN KEY (claimant_id) REFERENCES users(user_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_claim_found_user
        UNIQUE (found_id, claimant_id)
);
