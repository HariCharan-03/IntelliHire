# IntelliHire — Database Design & Schema Specification

## 1. Database Specifications
- **Database Engine**: MySQL 8.0+ / 26.x
- **Storage Engine**: InnoDB (ACID-compliant transactions, foreign keys, row-level locking)
- **Character Set**: `utf8mb4`
- **Collation**: `utf8mb4_unicode_ci`
- **Database Name**: `intellihire_db`

---

## 2. Entity-Relationship Overview

```mermaid
erDiagram
    users ||--o| student_profiles : "has"
    users ||--o| recruiter_profiles : "has"
    users ||--o{ notifications : "receives"
    users ||--o{ audit_logs : "triggers"
    users ||--o{ application_status_history : "records"

    student_profiles ||--o{ resumes : "uploads"
    student_profiles ||--o{ student_skills : "possesses"
    student_profiles ||--o{ applications : "submits"

    skills ||--o{ student_skills : "referenced_in"
    skills ||--o{ job_required_skills : "required_in"

    recruiter_profiles ||--o{ jobs : "publishes"
    jobs ||--o{ job_required_skills : "specifies"
    jobs ||--o{ applications : "receives"

    applications ||--o{ application_status_history : "logs"
```

---

## 3. Table Catalog & Constraint Definitions

### 1. `users`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `user_id` | INT | PK, AUTO_INCREMENT | Unique user identifier |
| `full_name` | VARCHAR(100) | NOT NULL | User's full display name |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE, INDEX | User login email |
| `password_hash` | VARCHAR(255) | NOT NULL | BCrypt hashed password |
| `role` | ENUM | NOT NULL | `STUDENT`, `RECRUITER`, `ADMIN` |
| `account_status` | ENUM | NOT NULL, DEFAULT 'ACTIVE' | `ACTIVE`, `INACTIVE` |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Account creation time |
| `updated_at` | TIMESTAMP | ON UPDATE CURRENT_TIMESTAMP | Last modification time |

### 2. `student_profiles`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `student_id` | INT | PK, AUTO_INCREMENT | Unique student profile ID |
| `user_id` | INT | NOT NULL, UNIQUE, FK -> users | Associated user account |
| `phone` | VARCHAR(25) | NULL | Contact phone number |
| `education` | VARCHAR(200) | NULL | University and degree |
| `graduation_year` | INT | NULL | Year of graduation |
| `experience_summary`| VARCHAR(500) | NULL | Short summary of internships |
| `profile_summary` | TEXT | NULL | Full bio / career objective |

### 3. `recruiter_profiles`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `recruiter_id` | INT | PK, AUTO_INCREMENT | Unique recruiter profile ID |
| `user_id` | INT | NOT NULL, UNIQUE, FK -> users | Associated user account |
| `company_name` | VARCHAR(150) | NOT NULL | Hiring company name |
| `company_description`| TEXT | NULL | Corporate overview |
| `company_website` | VARCHAR(200) | NULL | Corporate website URL |
| `designation` | VARCHAR(100) | NULL | Recruiter title |

### 4. `resumes`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `resume_id` | INT | PK, AUTO_INCREMENT | Unique resume ID |
| `student_id` | INT | NOT NULL, FK -> student_profiles | Associated student |
| `original_filename` | VARCHAR(255) | NOT NULL | Original uploaded filename |
| `storage_path` | VARCHAR(500) | NOT NULL | Controlled local filesystem path |
| `extracted_text` | LONGTEXT | NULL | Plain text extracted via PDFBox |
| `uploaded_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Upload timestamp |
| `processing_status` | ENUM | NOT NULL, DEFAULT 'PENDING' | `PENDING`, `PROCESSED`, `FAILED` |

### 5. `skills` (Master Dictionary)
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `skill_id` | INT | PK, AUTO_INCREMENT | Unique skill identifier |
| `skill_name` | VARCHAR(100) | NOT NULL | Canonical display name |
| `normalized_skill_name` | VARCHAR(100) | NOT NULL, UNIQUE, INDEX | Lowercase normalized key |
| `category` | VARCHAR(50) | DEFAULT 'General' | Skill category |

### 6. `student_skills`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `student_id` | INT | PK (Composite), FK -> student_profiles | Associated candidate |
| `skill_id` | INT | PK (Composite), FK -> skills | Associated skill |
| `source` | ENUM | NOT NULL, DEFAULT 'MANUAL' | `MANUAL`, `EXTRACTED` |
| `confidence` | DECIMAL(4,2)| DEFAULT 1.00 | Parsing confidence rating |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Recorded date |

### 7. `jobs`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `job_id` | INT | PK, AUTO_INCREMENT | Unique job opening ID |
| `recruiter_id` | INT | NOT NULL, FK -> recruiter_profiles | Owning recruiter |
| `title` | VARCHAR(150) | NOT NULL, INDEX | Role title |
| `company_name` | VARCHAR(150) | NOT NULL | Company name |
| `description` | TEXT | NOT NULL | Full job description |
| `location` | VARCHAR(100) | NOT NULL | Work location |
| `employment_type` | ENUM | NOT NULL, DEFAULT 'FULL_TIME' | `FULL_TIME`, `PART_TIME`, `INTERNSHIP`, `CONTRACT` |
| `experience_level` | ENUM | NOT NULL, DEFAULT 'ENTRY' | `ENTRY`, `MID`, `SENIOR` |
| `deadline` | DATE | NULL | Application cutoff |
| `openings` | INT | NOT NULL, DEFAULT 1 | Headcount openings |
| `job_status` | ENUM | NOT NULL, DEFAULT 'ACTIVE', INDEX | `ACTIVE`, `CLOSED`, `ARCHIVED` |

### 8. `job_required_skills`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `job_id` | INT | PK (Composite), FK -> jobs | Associated job |
| `skill_id` | INT | PK (Composite), FK -> skills | Required skill |
| `importance_weight`| DECIMAL(3,2)| NOT NULL, DEFAULT 1.00 | Weight for weighted matching (1.0-3.0) |
| `is_mandatory` | BOOLEAN | NOT NULL, DEFAULT TRUE | Mandatory vs preferred requirement |

### 9. `applications`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `application_id` | INT | PK, AUTO_INCREMENT | Unique application submission ID |
| `student_id` | INT | NOT NULL, FK -> student_profiles | Applying candidate |
| `job_id` | INT | NOT NULL, FK -> jobs | Target job opening |
| `match_score` | DECIMAL(5,2)| NOT NULL, DEFAULT 0.00 | Computed match score at submission |
| `application_status`| ENUM | NOT NULL, DEFAULT 'SUBMITTED', INDEX | `SUBMITTED`, `UNDER_REVIEW`, `SHORTLISTED`, `INTERVIEW`, `SELECTED`, `REJECTED` |
| `applied_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Application submission timestamp |
| `recruiter_notes` | TEXT | NULL | Evaluator comments |
| *Composite Unique* | UNIQUE | `(student_id, job_id)` | Prevents duplicate applications |

### 10. `application_status_history`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `history_id` | INT | PK, AUTO_INCREMENT | Unique history record ID |
| `application_id` | INT | NOT NULL, FK -> applications | Associated application |
| `previous_status` | VARCHAR(50) | NULL | State prior to transition |
| `new_status` | VARCHAR(50) | NOT NULL | State after transition |
| `changed_by` | INT | NULL, FK -> users | User ID of evaluator |
| `changed_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Timestamp of state update |
| `notes` | VARCHAR(255) | NULL | Transition remarks |

### 11. `notifications`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `notification_id` | INT | PK, AUTO_INCREMENT | Unique alert ID |
| `user_id` | INT | NOT NULL, FK -> users | Recipient user ID |
| `title` | VARCHAR(150) | NOT NULL | Notification title |
| `message` | TEXT | NOT NULL | Detailed message |
| `is_read` | BOOLEAN | NOT NULL, DEFAULT FALSE, INDEX | Read acknowledgement flag |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Alert generation time |

### 12. `audit_logs`
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `audit_id` | INT | PK, AUTO_INCREMENT | Unique audit log ID |
| `actor_user_id` | INT | NULL, FK -> users | Actor performing operation |
| `action_type` | VARCHAR(50) | NOT NULL | Operation code (e.g. `LOGIN`, `APPLY_JOB`, `STATUS_CHANGE`) |
| `entity_type` | VARCHAR(50) | NOT NULL | Target entity type (`USER`, `JOB`, `APPLICATION`) |
| `entity_id` | INT | NULL | Target record ID |
| `action_details` | TEXT | NULL | Human-readable audit narrative |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP, INDEX | Action timestamp |

---

## 4. Transaction Integrity Principles
All multi-statement operations are guarded with explicit JDBC transaction boundaries:
1. **Job Application Submission**:
   - `conn.setAutoCommit(false)`
   - Insert into `applications`
   - Insert into `application_status_history`
   - `conn.commit()`
2. **Application Status Lifecycle Transitions**:
   - `conn.setAutoCommit(false)`
   - Read current status
   - Verify transition validity (`currentStatus.canTransitionTo(targetStatus)`)
   - Update `applications.application_status`
   - Insert into `application_status_history`
   - `conn.commit()`
3. **Job Posting with Required Skills**:
   - `conn.setAutoCommit(false)`
   - Insert into `jobs` (generate `job_id`)
   - Batch insert into `job_required_skills`
   - `conn.commit()`
