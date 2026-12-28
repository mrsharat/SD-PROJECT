-- ============================================================================
-- Veterinary Clinic Management System - Database Schema
-- Domain: Community and Services
-- Core Tables: owners, patients_pets, treatments
-- ============================================================================

CREATE DATABASE IF NOT EXISTS vet_clinic_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE vet_clinic_db;

-- 1. Owners Table
CREATE TABLE IF NOT EXISTS owners (
    owner_id    INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    email       VARCHAR(120) UNIQUE,
    address     VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Patients / Pets Table
CREATE TABLE IF NOT EXISTS patients_pets (
    pet_id         INT AUTO_INCREMENT PRIMARY KEY,
    owner_id       INT          NOT NULL,
    pet_name       VARCHAR(80)  NOT NULL,
    species        VARCHAR(50)  NOT NULL,
    breed          VARCHAR(80),
    gender         ENUM('Male', 'Female', 'Unknown') NOT NULL DEFAULT 'Unknown',
    date_of_birth  DATE,
    weight_kg      DECIMAL(6, 2),
    medical_notes  TEXT,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pets_owner
        FOREIGN KEY (owner_id) REFERENCES owners(owner_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- 3. Treatments Table
CREATE TABLE IF NOT EXISTS treatments (
    treatment_id           INT AUTO_INCREMENT PRIMARY KEY,
    pet_id                 INT            NOT NULL,
    treatment_date         DATE           NOT NULL,
    vet_name               VARCHAR(100)   NOT NULL,
    diagnosis              VARCHAR(255)   NOT NULL,
    treatment_description  TEXT,
    medication             VARCHAR(255),
    cost                   DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    follow_up_date         DATE,
    status                 ENUM('Scheduled', 'In Progress', 'Completed', 'Cancelled')
                               NOT NULL DEFAULT 'Scheduled',
    created_at             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_treatments_pet
        FOREIGN KEY (pet_id) REFERENCES patients_pets(pet_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

-- Helpful indexes for faster lookups and joins
CREATE INDEX idx_owners_name        ON owners(full_name);
CREATE INDEX idx_owners_phone       ON owners(phone);
CREATE INDEX idx_pets_owner         ON patients_pets(owner_id);
CREATE INDEX idx_pets_name          ON patients_pets(pet_name);
CREATE INDEX idx_treatments_pet     ON treatments(pet_id);
CREATE INDEX idx_treatments_date    ON treatments(treatment_date);
CREATE INDEX idx_treatments_status  ON treatments(status);
