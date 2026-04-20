-- ============================================================
--  database_setup.sql
--  Run this in MySQL Workbench, phpMyAdmin, or MySQL CLI
--  before launching the Java application.
-- ============================================================

-- 1. Create the database
CREATE DATABASE IF NOT EXISTS student_db;

-- 2. Switch to it
USE student_db;

-- 3. Create the students table
CREATE TABLE IF NOT EXISTS students (
    id      INT          AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    roll_no VARCHAR(50)  NOT NULL UNIQUE,
    course  VARCHAR(100) NOT NULL
);

-- 4. (Optional) Insert some sample data to verify everything works
INSERT INTO students (name, roll_no, course) VALUES
    ('Rahul Sharma',  'CS2024001', 'B.Tech CSE'),
    ('Priya Mehta',   'CS2024002', 'B.Tech IT'),
    ('Amit Verma',    'EC2024001', 'B.Tech ECE');

-- Confirm
SELECT * FROM students;
