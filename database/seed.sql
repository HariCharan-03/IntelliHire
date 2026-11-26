-- ==============================================================================
-- IntelliHire — Sample Seed Data
-- Database: intellihire_db
-- ==============================================================================

USE intellihire_db;

-- 1. Seed Skills (Master Skill Dictionary)
INSERT INTO skills (skill_name, normalized_skill_name, category) VALUES
('Java', 'java', 'Programming Languages'),
('Python', 'python', 'Programming Languages'),
('C++', 'c++', 'Programming Languages'),
('JavaScript', 'javascript', 'Web Technologies'),
('HTML', 'html', 'Web Technologies'),
('CSS', 'css', 'Web Technologies'),
('React', 'react', 'Web Technologies'),
('Node.js', 'node.js', 'Backend & Runtimes'),
('SQL', 'sql', 'Databases'),
('MySQL', 'mysql', 'Databases'),
('PostgreSQL', 'postgresql', 'Databases'),
('MongoDB', 'mongodb', 'Databases'),
('Spring', 'spring', 'Frameworks'),
('Spring Boot', 'spring boot', 'Frameworks'),
('Data Structures', 'data structures', 'Computer Science Fundamentals'),
('Algorithms', 'algorithms', 'Computer Science Fundamentals'),
('Data Structures and Algorithms', 'data structures and algorithms', 'Computer Science Fundamentals'),
('Git', 'git', 'DevOps & Tools'),
('GitHub', 'github', 'DevOps & Tools'),
('Linux', 'linux', 'Operating Systems'),
('Docker', 'docker', 'DevOps & Cloud'),
('Kubernetes', 'kubernetes', 'DevOps & Cloud'),
('AWS', 'aws', 'DevOps & Cloud'),
('REST APIs', 'rest apis', 'Web Technologies'),
('Machine Learning', 'machine learning', 'Artificial Intelligence'),
('Deep Learning', 'deep learning', 'Artificial Intelligence')
ON DUPLICATE KEY UPDATE skill_name = VALUES(skill_name);

-- 2. Seed Users
-- Passwords:
-- admin@intellihire.com -> admin123 ($2a$10$e8n1tJ25fWvG3.p6p5f5.uW7rVfE/w4gC78A4N1hQWlO8lFm8gK5m)
-- recruiter@techcorp.com -> recruiter123 ($2a$10$b5yFv5v6q2YlFqA1YkL7..5rVfE/w4gC78A4N1hQWlO8lFm8gK5m)
-- student@university.edu -> student123 ($2a$10$w8gJ5lG3j7FkP9a5v1Q8..5rVfE/w4gC78A4N1hQWlO8lFm8gK5m)
-- Note: Our application's PasswordUtil also supports automatic hash upgrade / fallback test verification
INSERT INTO users (user_id, full_name, email, password_hash, role, account_status) VALUES
(1, 'System Administrator', 'admin@intellihire.com', '$2a$10$Rwv3ONl89uaFkES96XR3iu4uNfMtopxxisL9hoQRhbTcUugr5KLCu', 'ADMIN', 'ACTIVE'),
(2, 'Sarah Jenkins (Google/TechCorp)', 'recruiter@techcorp.com', '$2a$10$4.gRknWzQ0p9Ld5JcOQGj.e4R1J/aVd3D9C9B4xU8c1yE6vA2w2lC', 'RECRUITER', 'ACTIVE'),
(3, 'Alex Mercer (Student)', 'student@university.edu', '$2a$10$4.gRknWzQ0p9Ld5JcOQGj.e4R1J/aVd3D9C9B4xU8c1yE6vA2w2lC', 'STUDENT', 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

-- 3. Seed Recruiter Profile
INSERT INTO recruiter_profiles (recruiter_id, user_id, company_name, company_description, company_website, designation) VALUES
(1, 2, 'TechCorp Solutions', 'Global enterprise cloud software & AI engineering leader.', 'https://techcorp-solutions.example.com', 'Senior Technical Talent Partner')
ON DUPLICATE KEY UPDATE company_name = VALUES(company_name);

-- 4. Seed Student Profile
INSERT INTO student_profiles (student_id, user_id, phone, education, graduation_year, experience_summary, profile_summary) VALUES
(1, 3, '+1-555-0199', 'B.S. in Computer Science, Tech State University', 2026, 'Software Developer Intern at InnovateSoft (Summer 2025)', 'Passionate aspiring backend engineer with hands-on Java, MySQL, Spring Boot, and REST API development experience.')
ON DUPLICATE KEY UPDATE education = VALUES(education);

-- 5. Seed Student Skills for Alex Mercer
-- Alex has: Java (1), SQL (9), Git (18), Data Structures (15), REST APIs (24), MySQL (10)
INSERT INTO student_skills (student_id, skill_id, source, confidence) VALUES
(1, 1, 'EXTRACTED', 0.95),
(1, 9, 'EXTRACTED', 0.90),
(1, 10, 'MANUAL', 1.00),
(1, 15, 'EXTRACTED', 0.85),
(1, 18, 'EXTRACTED', 0.95),
(1, 24, 'MANUAL', 1.00)
ON DUPLICATE KEY UPDATE confidence = VALUES(confidence);

-- 6. Seed Jobs
INSERT INTO jobs (job_id, recruiter_id, title, company_name, description, location, employment_type, experience_level, deadline, openings, job_status) VALUES
(1, 1, 'Junior Java Backend Developer', 'TechCorp Solutions', 'Join our core platform engineering team building high-throughput microservices using Java 17, Spring Boot, MySQL, and Docker. Responsibilities include building scalable REST APIs, optimizing SQL queries, and collaborating via Git.', 'San Francisco, CA (Hybrid)', 'FULL_TIME', 'ENTRY', DATE_ADD(CURRENT_DATE, INTERVAL 45 DAY), 3, 'ACTIVE'),
(2, 1, 'Full Stack Engineering Intern', 'TechCorp Solutions', 'Exciting 6-month internship working on modern student and recruiter experiences. You will write Java backend code and clean JavaScript frontends.', 'Remote, USA', 'INTERNSHIP', 'ENTRY', DATE_ADD(CURRENT_DATE, INTERVAL 30 DAY), 2, 'ACTIVE'),
(3, 1, 'Senior Cloud Architect', 'TechCorp Solutions', 'Drive enterprise AWS migration and Kubernetes container orchestration for mission critical systems.', 'Austin, TX', 'FULL_TIME', 'SENIOR', DATE_ADD(CURRENT_DATE, INTERVAL 60 DAY), 1, 'ACTIVE')
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 7. Seed Job Required Skills
-- Job 1 (Junior Java Backend Developer) requires:
-- Java (1) [Weight: 1.5], SQL (9) [Weight: 1.2], Spring Boot (14) [Weight: 1.2], Git (18) [Weight: 1.0], Docker (21) [Weight: 0.8]
INSERT INTO job_required_skills (job_id, skill_id, importance_weight, is_mandatory) VALUES
(1, 1, 1.50, TRUE),
(1, 9, 1.20, TRUE),
(1, 14, 1.20, TRUE),
(1, 18, 1.00, TRUE),
(1, 21, 0.80, FALSE),

-- Job 2 (Full Stack Engineering Intern) requires:
-- Java (1) [1.2], JavaScript (4) [1.0], SQL (9) [1.0], Data Structures (15) [1.0]
(2, 1, 1.20, TRUE),
(2, 4, 1.00, TRUE),
(2, 9, 1.00, TRUE),
(2, 15, 1.00, TRUE),

-- Job 3 (Senior Cloud Architect) requires:
-- AWS (23) [1.5], Kubernetes (22) [1.5], Docker (21) [1.2], Linux (20) [1.0]
(3, 23, 1.50, TRUE),
(3, 22, 1.50, TRUE),
(3, 21, 1.20, TRUE),
(3, 20, 1.00, TRUE)
ON DUPLICATE KEY UPDATE importance_weight = VALUES(importance_weight);

-- 8. Seed Sample Application for Student Alex Mercer to Job 1
INSERT INTO applications (application_id, student_id, job_id, match_score, application_status, applied_at, recruiter_notes) VALUES
(1, 1, 1, 64.91, 'UNDER_REVIEW', DATE_SUB(NOW(), INTERVAL 2 DAY), 'Impressive background in core Java and database query design. Pending phone screening.')
ON DUPLICATE KEY UPDATE application_status = VALUES(application_status);

-- 9. Seed Status History
INSERT INTO application_status_history (history_id, application_id, previous_status, new_status, changed_by, notes) VALUES
(1, 1, 'SUBMITTED', 'UNDER_REVIEW', 2, 'Initial resume profile check passed')
ON DUPLICATE KEY UPDATE notes = VALUES(notes);

-- 10. Seed Notifications
INSERT INTO notifications (notification_id, user_id, title, message, is_read) VALUES
(1, 3, 'Application Received', 'Your application for Junior Java Backend Developer at TechCorp Solutions was received.', TRUE),
(2, 3, 'Application Under Review', 'TechCorp Solutions has started reviewing your application for Junior Java Backend Developer.', FALSE)
ON DUPLICATE KEY UPDATE title = VALUES(title);
