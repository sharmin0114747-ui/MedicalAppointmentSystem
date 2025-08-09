-- Create database
CREATE DATABASE IF NOT EXISTS clinic_db;
USE clinic_db;

-- Create admins table
CREATE TABLE IF NOT EXISTS admins (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL
);

-- Create patients table
CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(10) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

-- Create doctors table
CREATE TABLE IF NOT EXISTS doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialty VARCHAR(100) NOT NULL
);

-- Create appointments table
CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    date DATE NOT NULL,
    time TIME NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
);

-- Insert default admin account
INSERT INTO admins (username, password) VALUES ('admin', 'admin123')
ON DUPLICATE KEY UPDATE password = 'admin123';

-- Insert sample data for testing
INSERT INTO patients (name, age, gender, phone) VALUES 
('John Doe', 30, 'Male', '123-456-7890'),
('Jane Smith', 25, 'Female', '098-765-4321'),
('Bob Johnson', 45, 'Male', '555-123-4567')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO doctors (name, specialty) VALUES 
('Dr. Sarah Wilson', 'Cardiology'),
('Dr. Michael Brown', 'Dermatology'),
('Dr. Emily Davis', 'Pediatrics')
ON DUPLICATE KEY UPDATE name = VALUES(name);
