-- ============================================================
-- JobPort Database Schema
-- Run this in MySQL before starting the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS jobport_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE jobport_db;

-- ---- Users Table ----
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,         -- BCrypt hashed
    role        ENUM('STUDENT','RECRUITER','ADMIN') NOT NULL DEFAULT 'STUDENT',
    phone       VARCHAR(20),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role  (role)
) ENGINE=InnoDB;

-- ---- Jobs Table ----
CREATE TABLE IF NOT EXISTS jobs (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    title        VARCHAR(150) NOT NULL,
    company      VARCHAR(100) NOT NULL,
    location     VARCHAR(100) NOT NULL,
    description  TEXT        NOT NULL,
    requirements TEXT,
    salary       VARCHAR(100),
    job_type     ENUM('FULL_TIME','PART_TIME','INTERNSHIP','CONTRACT','REMOTE') NOT NULL,
    recruiter_id BIGINT NOT NULL,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    active       TINYINT(1) DEFAULT 1,
    FOREIGN KEY (recruiter_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_jobs_active     (active),
    INDEX idx_jobs_recruiter  (recruiter_id),
    FULLTEXT INDEX ft_jobs    (title, company, location)
) ENGINE=InnoDB;

-- ---- Applications Table ----
CREATE TABLE IF NOT EXISTS applications (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id       BIGINT NOT NULL,
    student_id   BIGINT NOT NULL,
    resume_path  VARCHAR(255),
    cover_letter TEXT,
    status       ENUM('PENDING','REVIEWED','ACCEPTED','REJECTED') DEFAULT 'PENDING',
    applied_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (job_id)     REFERENCES jobs(id)  ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY  uq_application (job_id, student_id),
    INDEX idx_app_student (student_id),
    INDEX idx_app_job     (job_id)
) ENGINE=InnoDB;


-- ============================================================
-- Seed Data (Demo accounts — remove in production)
-- ============================================================

-- Admin account (password: admin123)
INSERT IGNORE INTO users (name, email, password, role)
VALUES (
    'Admin User',
    'admin@jobport.com',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6NKnm',
    'ADMIN'
);

-- Demo recruiter (password: recruiter123)
INSERT IGNORE INTO users (name, email, password, role, phone)
VALUES (
    'Priya Sharma',
    'recruiter@techcorp.com',
    '$2a$10$eACCYoNOHEqXve8aIWT8Nu3PkMXWBaOxJ9RuebyGYcSWZkWuD5fy6',
    'RECRUITER',
    '9876543210'
);

-- Demo student (password: student123)
INSERT IGNORE INTO users (name, email, password, role, phone)
VALUES (
    'Rahul Kumar',
    'student@test.com',
    '$2a$10$Dow8bFJFoVkiBvXJ4pnF5uxBpZZSwqIlDW1K3jm6D2pTj3HCnF1se',
    'STUDENT',
    '9123456789'
);
