-- Sample data for testing the Medical Appointment Booking System
-- Run this after clinic_db_setup.sql

USE clinic_db;

-- Insert sample patients
INSERT INTO patients (name, age, gender, phone) VALUES 
('John Doe', 30, 'Male', '123-456-7890'),
('Jane Smith', 25, 'Female', '098-765-4321'),
('Bob Johnson', 45, 'Male', '555-123-4567'),
('Alice Brown', 35, 'Female', '777-888-9999'),
('Charlie Wilson', 28, 'Male', '444-555-6666')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Insert sample doctors
INSERT INTO doctors (name, specialty) VALUES 
('Dr. Sarah Wilson', 'Cardiology'),
('Dr. Michael Brown', 'Dermatology'),
('Dr. Emily Davis', 'Pediatrics'),
('Dr. James Miller', 'Orthopedics'),
('Dr. Lisa Garcia', 'Neurology')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Insert sample appointments
INSERT INTO appointments (patient_id, doctor_id, date, time, status) VALUES 
(1, 1, '2024-01-15', '09:00:00', 'Scheduled'),
(2, 2, '2024-01-15', '10:30:00', 'Scheduled'),
(3, 3, '2024-01-16', '14:00:00', 'Scheduled'),
(4, 1, '2024-01-17', '11:00:00', 'Scheduled'),
(5, 4, '2024-01-18', '15:30:00', 'Scheduled')
ON DUPLICATE KEY UPDATE status = VALUES(status);

-- Display inserted data counts
SELECT 
    (SELECT COUNT(*) FROM patients) as Total_Patients,
    (SELECT COUNT(*) FROM doctors) as Total_Doctors,
    (SELECT COUNT(*) FROM appointments) as Total_Appointments,
    (SELECT COUNT(*) FROM admins) as Total_Admins;
