-- ============================================================================
-- Veterinary Clinic Management System - Sample Data
-- Run this after sql/schema.sql to populate initial test records.
-- ============================================================================

USE vet_clinic_db;

INSERT INTO owners (full_name, phone, email, address) VALUES
('Aarav Sharma',    '9876543210', 'aarav.sharma@example.com',   '12 MG Road, Bengaluru'),
('Priya Nair',      '9123456780', 'priya.nair@example.com',     '45 Indiranagar, Bengaluru'),
('Rohan Kulkarni',  '9988776655', 'rohan.k@example.com',        '78 Koramangala, Bengaluru'),
('Meera Iyer',      '9001122334', 'meera.iyer@example.com',     '21 Jayanagar, Bengaluru');

INSERT INTO patients_pets (owner_id, pet_name, species, breed, gender, date_of_birth, weight_kg, medical_notes) VALUES
(1, 'Bruno',   'Dog',    'Golden Retriever', 'Male',   '2022-04-15', 28.50, 'Allergic to poultry treats'),
(1, 'Milo',    'Cat',    'Persian',          'Male',   '2023-08-10',  4.20, 'Indoor cat, annual vaccines up to date'),
(2, 'Bella',   'Dog',    'Beagle',           'Female', '2021-11-02', 11.40, 'Mild ear sensitivity'),
(3, 'Kiwi',    'Bird',   'Cockatiel',        'Female', '2024-01-20',  0.09, 'Regular wing trim needed'),
(4, 'Snowy',   'Rabbit', 'Holland Lop',      'Male',   '2023-05-12',  1.80, 'Dental check recommended every 6 months');

INSERT INTO treatments (pet_id, treatment_date, vet_name, diagnosis, treatment_description, medication, cost, follow_up_date, status) VALUES
(1, '2026-12-10', 'Dr. Kavita Rao',   'Annual Vaccination',       'Administered rabies and DHPP booster shots',          'Rabies Vaccine, DHPP',     1200.00, '2027-12-10', 'Completed'),
(1, '2026-12-22', 'Dr. Vikram Menon', 'Skin Allergy',             'Topical soothing wash and diet consultation',         'Antihistamine 10mg',        850.00, '2027-01-05', 'In Progress'),
(2, '2026-12-15', 'Dr. Kavita Rao',   'Routine Health Checkup',   'General physical exam, temperature and coat check',   'Deworming Tablet',          600.00, '2027-06-15', 'Completed'),
(3, '2026-12-20', 'Dr. Ananya Sen',   'Ear Infection',            'Cleaned ear canal and prescribed antibiotic drops',   'Otic Antibiotic Drops',     950.00, '2027-01-03', 'Completed'),
(4, '2026-12-28', 'Dr. Vikram Menon', 'Beak & Wing Trim',         'Scheduled routine grooming and checkup',              'None',                      400.00, '2027-03-28', 'Scheduled'),
(5, '2026-12-29', 'Dr. Ananya Sen',   'Dental Inspection',        'Check molar alignment and appetite review',           'Vitamin Supplement',        750.00, '2027-01-12', 'Scheduled');
