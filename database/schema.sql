-- ==============================================================================
-- IntelliHire — Database Schema Definition
-- Database: intellihire_db
-- Target: MySQL 8.0+
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS intellihire_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE intellihire_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'RECRUITER', 'ADMIN') NOT NULL,
    account_status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
) ENGINE=InnoDB;

-- 2. Student Profiles Table
CREATE TABLE IF NOT EXISTS student_profiles (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    phone VARCHAR(25),
    education VARCHAR(200),
    graduation_year INT,
    experience_summary VARCHAR(500),
    profile_summary TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) 
        REFERENCES users (user_id) ON DELETE CASCADE,
    INDEX idx_student_user (user_id)
) ENGINE=InnoDB;

-- 3. Recruiter Profiles Table
CREATE TABLE IF NOT EXISTS recruiter_profiles (
    recruiter_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    company_name VARCHAR(150) NOT NULL,
    company_description TEXT,
    company_website VARCHAR(200),
    designation VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_recruiter_user FOREIGN KEY (user_id) 
        REFERENCES users (user_id) ON DELETE CASCADE,
    INDEX idx_recruiter_user (user_id)
) ENGINE=InnoDB;

-- 4. Resumes Table
CREATE TABLE IF NOT EXISTS resumes (
    resume_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    storage_path VARCHAR(500) NOT NULL,
    extracted_text LONGTEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processing_status ENUM('PENDING', 'PROCESSED', 'FAILED') NOT NULL DEFAULT 'PENDING',
    CONSTRAINT fk_resume_student FOREIGN KEY (student_id) 
        REFERENCES student_profiles (student_id) ON DELETE CASCADE,
    INDEX idx_resume_student (student_id)
) ENGINE=InnoDB;

-- 5. Skills Master Dictionary Table
CREATE TABLE IF NOT EXISTS skills (
    skill_id INT AUTO_INCREMENT PRIMARY KEY,
    skill_name VARCHAR(100) NOT NULL,
    normalized_skill_name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50) DEFAULT 'General',
    INDEX idx_skill_normalized (normalized_skill_name)
) ENGINE=InnoDB;

-- 6. Student Skills Mapping Table
CREATE TABLE IF NOT EXISTS student_skills (
    student_id INT NOT NULL,
    skill_id INT NOT NULL,
    source ENUM('MANUAL', 'EXTRACTED') NOT NULL DEFAULT 'MANUAL',
    confidence DECIMAL(4, 2) DEFAULT 1.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id, skill_id),
    CONSTRAINT fk_student_skills_student FOREIGN KEY (student_id) 
        REFERENCES student_profiles (student_id) ON DELETE CASCADE,
    CONSTRAINT fk_student_skills_skill FOREIGN KEY (skill_id) 
        REFERENCES skills (skill_id) ON DELETE CASCADE,
    INDEX idx_ss_student (student_id),
    INDEX idx_ss_skill (skill_id)
) ENGINE=InnoDB;

-- 7. Jobs Table
CREATE TABLE IF NOT EXISTS jobs (
    job_id INT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(100) NOT NULL,
    employment_type ENUM('FULL_TIME', 'PART_TIME', 'INTERNSHIP', 'CONTRACT') NOT NULL DEFAULT 'FULL_TIME',
    experience_level ENUM('ENTRY', 'MID', 'SENIOR') NOT NULL DEFAULT 'ENTRY',
    deadline DATE,
    openings INT NOT NULL DEFAULT 1,
    job_status ENUM('ACTIVE', 'CLOSED', 'ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobs_recruiter FOREIGN KEY (recruiter_id) 
        REFERENCES recruiter_profiles (recruiter_id) ON DELETE CASCADE,
    INDEX idx_jobs_status (job_status),
    INDEX idx_jobs_recruiter (recruiter_id),
    INDEX idx_jobs_title (title)
) ENGINE=InnoDB;

-- 8. Job Required Skills Table
CREATE TABLE IF NOT EXISTS job_required_skills (
    job_id INT NOT NULL,
    skill_id INT NOT NULL,
    importance_weight DECIMAL(3, 2) NOT NULL DEFAULT 1.00,
    is_mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (job_id, skill_id),
    CONSTRAINT fk_jrs_job FOREIGN KEY (job_id) 
        REFERENCES jobs (job_id) ON DELETE CASCADE,
    CONSTRAINT fk_jrs_skill FOREIGN KEY (skill_id) 
        REFERENCES skills (skill_id) ON DELETE CASCADE,
    INDEX idx_jrs_job (job_id),
    INDEX idx_jrs_skill (skill_id)
) ENGINE=InnoDB;

-- 9. Applications Table
CREATE TABLE IF NOT EXISTS applications (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    job_id INT NOT NULL,
    match_score DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    application_status ENUM('SUBMITTED', 'UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW', 'SELECTED', 'REJECTED') NOT NULL DEFAULT 'SUBMITTED',
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    interview_time DATETIME,
    interview_location VARCHAR(255),
    recruiter_notes TEXT,
    CONSTRAINT uq_student_job_app UNIQUE (student_id, job_id),
    CONSTRAINT fk_app_student FOREIGN KEY (student_id) 
        REFERENCES student_profiles (student_id) ON DELETE CASCADE,
    CONSTRAINT fk_app_job FOREIGN KEY (job_id) 
        REFERENCES jobs (job_id) ON DELETE CASCADE,
    INDEX idx_app_student (student_id),
    INDEX idx_app_job (job_id),
    INDEX idx_app_status (application_status)
) ENGINE=InnoDB;

-- 10. Application Status History Table
CREATE TABLE IF NOT EXISTS application_status_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT NOT NULL,
    previous_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_by INT,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes VARCHAR(255),
    CONSTRAINT fk_ash_app FOREIGN KEY (application_id) 
        REFERENCES applications (application_id) ON DELETE CASCADE,
    CONSTRAINT fk_ash_user FOREIGN KEY (changed_by) 
        REFERENCES users (user_id) ON DELETE SET NULL,
    INDEX idx_ash_app (application_id)
) ENGINE=InnoDB;

-- 11. Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) 
        REFERENCES users (user_id) ON DELETE CASCADE,
    INDEX idx_notif_user_unread (user_id, is_read)
) ENGINE=InnoDB;

-- 12. Audit Logs Table
CREATE TABLE IF NOT EXISTS audit_logs (
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id INT,
    action_type VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id INT,
    action_details TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (actor_user_id) 
        REFERENCES users (user_id) ON DELETE SET NULL,
    INDEX idx_audit_created (created_at)
) ENGINE=InnoDB;
