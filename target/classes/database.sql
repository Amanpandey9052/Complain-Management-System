-- ==========================================================
-- AI-Powered College Complaint Management System (MySQL 8+)
-- Canonical SQL Schema & Initial Reference Data
-- Location: src/main/resources/database.sql
-- ==========================================================

CREATE DATABASE IF NOT EXISTS college_complaint_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE college_complaint_db;

-- 1. Users Table (Students, Solvers, Admins)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    solver_type VARCHAR(30),
    roll_number VARCHAR(50),
    course VARCHAR(80),
    branch VARCHAR(80),
    semester VARCHAR(30),
    active BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    UNIQUE KEY uk_users_roll_number (roll_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Campus Locations Table
CREATE TABLE IF NOT EXISTS locations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    location_type VARCHAR(30) NOT NULL,
    total_floors INT NOT NULL DEFAULT 0,
    has_rooms BIT(1) NOT NULL DEFAULT b'1',
    description VARCHAR(255),
    active BIT(1) NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    UNIQUE KEY uk_locations_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Complaint Categories Table
CREATE TABLE IF NOT EXISTS complaint_categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    default_solver_type VARCHAR(30) NOT NULL,
    estimated_hours INT NOT NULL DEFAULT 4,
    description VARCHAR(255),
    active BIT(1) NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Complaints Table
CREATE TABLE IF NOT EXISTS complaints (
    id BIGINT NOT NULL AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    solver_id BIGINT,
    location_id BIGINT,
    location_name VARCHAR(120) NOT NULL,
    floor VARCHAR(50),
    room VARCHAR(80),
    category VARCHAR(80) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    ai_estimated_time VARCHAR(50),
    ai_suggested_category VARCHAR(80),
    ai_recommended_solver_type VARCHAR(30),
    progress_remarks TEXT,
    resolution_description TEXT,
    escalated BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    resolved_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_complaints_student FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_complaints_solver FOREIGN KEY (solver_id) REFERENCES users (id),
    CONSTRAINT fk_complaints_location FOREIGN KEY (location_id) REFERENCES locations (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Complaint Chat Messages Table
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    sender_name VARCHAR(120) NOT NULL,
    sender_role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_messages_complaint FOREIGN KEY (complaint_id) REFERENCES complaints (id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Reference Locations (also seeded automatically by DataInitializer if empty)
INSERT IGNORE INTO locations (name, location_type, total_floors, has_rooms, description, active) VALUES
('A Block', 'BLOCK', 4, b'1', 'Academic Block A', b'1'),
('B Block', 'BLOCK', 4, b'1', 'Academic Block B', b'1'),
('C Block', 'BLOCK', 4, b'1', 'Academic Block C', b'1'),
('D Block', 'BLOCK', 4, b'1', 'Academic Block D', b'1'),
('F Block', 'BLOCK', 4, b'1', 'Academic Block F', b'1'),
('Vidyavati Hostel', 'HOSTEL', 3, b'1', 'Vidyavati Hostel Building', b'1'),
('New Boys Hostel', 'HOSTEL', 3, b'1', 'New Boys Hostel Building', b'1'),
('Girls Hostel', 'HOSTEL', 3, b'1', 'Girls Hostel Building', b'1'),
('Canteen', 'OPEN_AREA', 0, b'0', 'Campus Canteen Area', b'1'),
('A Block Ground', 'OPEN_AREA', 0, b'0', 'Ground near A Block', b'1'),
('Main Gate Ground', 'OPEN_AREA', 0, b'0', 'Main Gate Ground', b'1'),
('Basketball Court', 'OPEN_AREA', 0, b'0', 'Campus Basketball Court', b'1'),
('Volleyball Court', 'OPEN_AREA', 0, b'0', 'Campus Volleyball Court', b'1'),
('C Block Ground', 'OPEN_AREA', 0, b'0', 'Ground near C Block', b'1'),
('New Boys Hostel Ground', 'OPEN_AREA', 0, b'0', 'Ground near New Boys Hostel', b'1');

-- Reference Complaint Categories (also seeded automatically by DataInitializer if empty)
INSERT IGNORE INTO complaint_categories (name, default_solver_type, estimated_hours, description, active) VALUES
('Electrical', 'ELECTRICIAN', 2, 'Power, lights, fans, AC, switches, and electrical wiring issues', b'1'),
('Plumbing', 'PLUMBER', 3, 'Water leakage, taps, pipes, washroom drainage, and water purifier plumbing', b'1'),
('Cleanliness & Maintenance', 'CARETAKER', 4, 'Classroom/hostel cleaning, furniture repair, doors, windows, and common areas', b'1'),
('Hostel & Discipline', 'WARDEN', 6, 'Hostel room allocation, curfew, mess, safety, and resident welfare issues', b'1'),
('General Campus Issue', 'CARETAKER', 6, 'Other general campus infrastructure or facility issues', b'1');

-- Note: Default accounts (admin@college.com, electrician@college.com, plumber@college.com,
-- caretaker@college.com, warden@college.com, aman@college.edu) are seeded securely with
-- BCrypt-hashed passwords on application startup by DataInitializer.java.
