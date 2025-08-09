-- ===============================================================================
--                    MEDICAL APPOINTMENT SYSTEM - COMPLETE AUTO SETUP
-- ===============================================================================
-- This script creates everything automatically - database, tables, and sample data
-- Safe to run multiple times - handles all edge cases
-- ===============================================================================

-- Drop and recreate database to ensure clean setup
DROP DATABASE IF EXISTS clinic_db;
CREATE DATABASE clinic_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE clinic_db;

-- ===============================================================================
-- CREATE ALL TABLES
-- ===============================================================================

-- Create admins table
CREATE TABLE admins (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    full_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create patients table
CREATE TABLE patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL CHECK (age > 0 AND age <= 150),
    gender VARCHAR(10) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    address TEXT,
    emergency_contact VARCHAR(100),
    emergency_phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create doctors table
CREATE TABLE doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialty VARCHAR(100) NOT NULL,
    qualification VARCHAR(200),
    experience_years INT DEFAULT 0,
    phone VARCHAR(20),
    email VARCHAR(100),
    consultation_fee DECIMAL(10,2) DEFAULT 0.00,
    available_days VARCHAR(50) DEFAULT 'Mon-Fri',
    available_hours VARCHAR(50) DEFAULT '09:00-17:00',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create appointments table
CREATE TABLE appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    date DATE NOT NULL,
    time TIME NOT NULL,
    status VARCHAR(20) DEFAULT 'Scheduled',
    notes TEXT,
    symptoms TEXT,
    diagnosis TEXT,
    prescription TEXT,
    follow_up_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    UNIQUE KEY unique_appointment (doctor_id, date, time)
);

-- ===============================================================================
-- INSERT SAMPLE DATA
-- ===============================================================================

-- Insert admin accounts
INSERT INTO admins (username, password, email, full_name) VALUES 
('admin', 'admin123', 'admin@clinic.com', 'System Administrator'),
('doctor_admin', 'doctor123', 'doctor.admin@clinic.com', 'Doctor Administrator');

-- Insert sample patients
INSERT INTO patients (name, age, gender, phone, email, address, emergency_contact, emergency_phone) VALUES 
('John Doe', 30, 'Male', '123-456-7890', 'john.doe@email.com', '123 Main St, City', 'Jane Doe', '123-456-7891'),
('Jane Smith', 25, 'Female', '098-765-4321', 'jane.smith@email.com', '456 Oak Ave, City', 'John Smith', '098-765-4322'),
('Bob Johnson', 45, 'Male', '555-123-4567', 'bob.johnson@email.com', '789 Pine Rd, City', 'Mary Johnson', '555-123-4568'),
('Alice Brown', 35, 'Female', '777-888-9999', 'alice.brown@email.com', '321 Elm St, City', 'Tom Brown', '777-888-9998'),
('Charlie Wilson', 28, 'Male', '444-555-6666', 'charlie.wilson@email.com', '654 Maple Dr, City', 'Sarah Wilson', '444-555-6667');

-- Insert sample doctors
INSERT INTO doctors (name, specialty, qualification, experience_years, phone, email, consultation_fee, available_days, available_hours) VALUES 
('Dr. Sarah Wilson', 'Cardiology', 'MD, FACC', 15, '555-001-0001', 'dr.wilson@clinic.com', 150.00, 'Mon-Fri', '09:00-17:00'),
('Dr. Michael Brown', 'Dermatology', 'MD, Dermatology', 12, '555-001-0002', 'dr.brown@clinic.com', 120.00, 'Mon-Sat', '08:00-16:00'),
('Dr. Emily Davis', 'Pediatrics', 'MD, Pediatrics', 10, '555-001-0003', 'dr.davis@clinic.com', 100.00, 'Mon-Fri', '10:00-18:00'),
('Dr. James Miller', 'Orthopedics', 'MD, MS Orthopedics', 18, '555-001-0004', 'dr.miller@clinic.com', 180.00, 'Tue-Sat', '09:00-17:00'),
('Dr. Lisa Anderson', 'Gynecology', 'MD, FACOG', 14, '555-001-0005', 'dr.anderson@clinic.com', 140.00, 'Mon-Fri', '09:00-16:00'),
('Dr. Robert Taylor', 'Neurology', 'MD, Neurology', 20, '555-001-0006', 'dr.taylor@clinic.com', 200.00, 'Mon-Thu', '10:00-15:00');

-- Insert sample appointments for demonstration
INSERT INTO appointments (patient_id, doctor_id, date, time, status, notes) VALUES
(1, 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', 'Scheduled', 'Regular checkup'),
(2, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:30:00', 'Scheduled', 'Skin consultation'),
(3, 3, DATE_ADD(CURDATE(), INTERVAL 3 DAY), '11:00:00', 'Scheduled', 'Child vaccination'),
(1, 2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '09:30:00', 'Completed', 'Follow-up visit'),
(4, 1, DATE_ADD(CURDATE(), INTERVAL 5 DAY), '15:00:00', 'Scheduled', 'Heart consultation'),
(5, 4, DATE_ADD(CURDATE(), INTERVAL 7 DAY), '13:00:00', 'Scheduled', 'Knee pain consultation');

-- ===============================================================================
-- VERIFICATION QUERIES
-- ===============================================================================

-- Show setup completion status
SELECT 'DATABASE SETUP COMPLETED SUCCESSFULLY!' AS Status;

SELECT 'Tables Created:' AS Info, COUNT(*) AS Count 
FROM information_schema.tables 
WHERE table_schema = 'clinic_db';

SELECT 'Admin Accounts:' AS Info, COUNT(*) AS Count FROM admins;
SELECT 'Sample Patients:' AS Info, COUNT(*) AS Count FROM patients;
SELECT 'Sample Doctors:' AS Info, COUNT(*) AS Count FROM doctors;
SELECT 'Sample Appointments:' AS Info, COUNT(*) AS Count FROM appointments;

-- Show sample data
SELECT 'ADMIN ACCOUNTS:' AS Info;
SELECT id, username, full_name, email FROM admins;

SELECT 'SAMPLE PATIENTS:' AS Info;
SELECT id, name, age, gender, phone FROM patients LIMIT 3;

SELECT 'SAMPLE DOCTORS:' AS Info;
SELECT id, name, specialty, consultation_fee FROM doctors LIMIT 3;

SELECT 'SAMPLE APPOINTMENTS:' AS Info;
SELECT a.id, p.name AS patient, d.name AS doctor, a.date, a.time, a.status 
FROM appointments a 
JOIN patients p ON a.patient_id = p.id 
JOIN doctors d ON a.doctor_id = d.id 
LIMIT 5;

-- Final success message
SELECT 
    '✅ SETUP COMPLETE!' AS Message,
    'Login with: admin / admin123' AS Login_Info,
    'Database: clinic_db is ready!' AS Database_Status;
