# IntelliHire — Academic Project Presentation Outline & Slide Deck

Use this slide-by-slide structure for academic evaluation, project defense, and viva presentations.

---

### Slide 1: Title & Project Identification
- **Project Title**: IntelliHire — Smart Recruitment & Deterministic Skill Discovery Platform
- **Course**: Advanced Java Programming (Academic Capstone Project)
- **Author**: Haricharan Bakkamanthala
- **Technology Stack**: Java 17, JavaFX 17 (OpenJFX), JavaFX CSS, MySQL 8.3 (Pure JDBC), Apache PDFBox 2.0, Apple Vision OCR, BCrypt, JUnit 5, Maven

---

### Slide 2: Problem Statement & Industry Gaps
- **Opaque Screening**: 75% of candidate resumes are silently rejected by black-box commercial ATS systems.
- **Naive Substring Matching**: Traditional keyword parsers produce high false-positive rates (e.g. matching "Java" inside "JavaScript").
- **Zero Actionable Feedback**: Rejected students receive no constructive guidance on how to bridge their technical skill gaps.
- **Scanned & Image Resume Blind Spots**: Standard text extractors crash or return blank text on image-based and scanned resumes.
- **Fragmented Recruitment Pipelines**: Job postings, candidate tracking, interview scheduling, and email communications are unlinked across different tools.

---

### Slide 3: Proposed Solution & Core Value Proposition
- **Role-Tailored Portals**: Dedicated, secure interfaces for Students, Recruiters, and Platform Administrators.
- **Dual-Engine Ingestion**: Apache PDFBox for textual PDFs + native Apple Vision OCR for scanned/photo resumes (`.jpg`, `.jpeg`, `.png`, `.webp`).
- **Deterministic Matching Engine**: Transparent mathematical compatibility calculations with recruiter-weighted scoring.
- **Actionable Curriculum Roadmaps**: Step-by-step technical roadmaps for every identified missing skill.
- **End-to-End Interview Pipeline**: Recruiter candidate review, interview scheduling modal with explicit Date/Time/Meet link, PDF dossier exports, and automated email dispatching.

---

### Slide 4: System Architecture & Layered Design
- **Presentation Layer (JavaFX 17)**: Declarative CSS design system (`style.css`), dynamic `TableView`, interactive charts (`PieChart`), custom dialogs, and Dark/Light theme toggle.
- **Business Logic Layer (Services)**: Cohesive service orchestration (`JobMatchingService`, `ResumeService`, `ApplicationService`, `AuthService`, `PdfReportService`, `EmailService`).
- **Data Access Layer (DAO Pattern)**: Parameterized JDBC access through dedicated DAOs (`UserDAO`, `JobDAO`, `ApplicationDAO`, `SkillDAO`, `AuditLogDAO`).
- **Persistence Layer (MySQL)**: 12 normalized tables on port `3307` with foreign key constraints, cascading deletes, and transaction isolation.

---

### Slide 5: Database Architecture & Pure JDBC Data Layer
- **12 Normalized Tables**: `users`, `student_profiles`, `recruiter_profiles`, `resumes`, `skills`, `student_skills`, `jobs`, `job_required_skills`, `applications`, `application_status_history`, `notifications`, `audit_logs`.
- **Pure JDBC Connectivity**: Powered by `mysql-connector-j:8.3.0` via `DatabaseConnectionManager.java`.
- **Zero SQL Injection Risk**: 100% of database interactions execute through `PreparedStatement` with typed parameter binding.
- **Atomic Transactions**: Multi-table operations utilize explicit `conn.setAutoCommit(false)`, `conn.commit()`, and `conn.rollback()` in `finally` blocks.

---

### Slide 6: Dual-Engine Resume Parser & Apple Vision OCR
- **Textual PDFs**: Ingested via Apache PDFBox `PDFTextStripper` with character encoding normalization and memory buffer pooling.
- **Image & Scanned Resumes**: Directly supports `.jpg`, `.jpeg`, `.png`, and `.webp`.
- **Native Vision Framework OCR**: Compiled Swift CLI binary invoking `VNRecognizeTextRequest` leveraging Apple Silicon Neural Engine for sub-second offline text recognition.
- **Boundary-Safe Keyword Extraction**: Regex-based word boundary tokenization (`\b`) matches synonyms without false positives.

---

### Slide 7: Job Matching Algorithm & Skill Gap Analysis
- **Basic Match Score Formula**:
  $$\text{Match \%} = \left(\frac{\text{Count of Matched Required Skills}}{\text{Total Required Skills for Job}}\right) \times 100$$
- **Weighted Scoring**: Recruiter skill priority weighting (Core 3x, Important 2x, Nice-to-have 1x).
- **Three-Way Classification**:
  1. *Matched Required Skills*
  2. *Missing Target Skills (Skill Gap)*
  3. *Additional Value-Add Competencies*
- **Curriculum Roadmap Generator**: Generates actionable study guides, recommended documentation, and key architecture projects for every missing skill.

---

### Slide 8: Enterprise Feature Highlights
- **Recruiter Interview Scheduler**: Interactive modal with JavaFX `DatePicker`, time slot selectors, location/Google Meet links, and candidate notes.
- **PDF Evaluation Dossier Export**: One-click Apache PDFBox export compiling an executive summary dossier with applicant metrics, skill breakdown, and roadmap.
- **Automated Email Dispatcher**: Live RFC 5321 SMTP transmission with STARTTLS/SSL and fallback logging to `reports/email_notifications.log`.
- **Real-time Notification Center**: Dynamic unread count badge in sidebar with instant single-item "Mark Read" and bulk mark read actions.
- **Admin Audit Filtering**: Immutable audit log with Action Type dropdown filters (`LOGIN`, `APPLY_JOB`, `SCHEDULE_INTERVIEW`, etc.) and live substring search.
- **Dark / Light Theme Toggle**: One-click visual style switching across cards, data tables, and modal dialogs.

---

### Slide 9: Core Java Concepts Demonstrated
- **Object-Oriented Programming**: Full encapsulation, inheritance, polymorphism, and abstraction.
- **Collections Framework**: `ArrayList`, `HashSet`, `HashMap`, Streams API, and Custom Comparators.
- **Multithreading**: `javafx.concurrent.Task` and `Platform.runLater` for non-blocking OCR and PDF parsing; bounded thread pools.
- **File Handling & I/O Streams**: Stream copying, path traversal defenses, RFC 4180 CSV export with UTF-8 BOM.
- **Exception Handling**: Five custom application exceptions (`ValidationException`, `DatabaseException`, etc.) and error dialogs.
- **Security & Hashing**: Salted BCrypt password encryption with 10 workload rounds.

---

### Slide 10: Testing, Quality Assurance & Verification
- **JUnit 5 Test Suite**: 13 automated test cases covering core matching algorithms, CSV export escaping, input validations, and JavaFX view factories.
- **Test Results**: 13/13 passing tests.
- **Packaging**: Maven Shade plugin generating a self-contained, standalone 40MB uber-JAR.

---

### Slide 11: Live Demonstration Flow
1. **Student Flow**: Upload resume (PDF or image) -> automatic skill detection -> view match percentage on jobs -> skill gap roadmap -> apply to job.
2. **Recruiter Flow**: Filter candidate pipeline by match score ($\ge 70\%$) -> evaluate dossier -> schedule interview with date, time, and meet URL.
3. **Admin Flow**: Inspect user directory -> filter immutable audit trail by action type and keywords -> view platform stats.

---

### Slide 12: Conclusion & Technical Highlights
- Delivered a complete, end-to-end recruitment management system meeting all academic criteria.
- 100% offline-first architecture with zero mandatory external API dependencies.
- Production-grade code hygiene with comprehensive exception handling, transaction safety, and clean UI design.
