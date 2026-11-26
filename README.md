# IntelliHire — AI-Powered Recruitment and Job Matching Platform

> **Advanced Java Desktop Application (Academic Capstone Project)**  
> Developed using **Java 17/21**, **JavaFX 17 (OpenJFX)**, **JavaFX CSS**, **MySQL (JDBC)**, **Apache PDFBox**, and **Maven**.

---

## 1. Project Overview

**IntelliHire** is a modern desktop recruitment and job-matching platform built for students and corporate recruiters. It bridges the employment gap through deterministic, rule-based skill matching, automated text and skill extraction from PDF resumes, transparent skill gap analysis with actionable learning recommendations, and end-to-end application lifecycle tracking.

The application adheres strictly to the constraints of an Advanced Java desktop application:
- **Graphical User Interface**: Modern, responsive **JavaFX 17** desktop interface with an enterprise design system defined in JavaFX CSS (`src/main/resources/css/style.css`).
- **Relational Persistence**: MySQL connected directly via JDBC `PreparedStatement` and atomic transaction control.
- **Multithreading**: Non-blocking background PDF extraction and API calls via JavaFX `Task` and bounded `ExecutorService` on the JavaFX Application Thread.
- **Core Concepts**: Collections Framework, I/O Streams with RFC 4180 CSV export, custom exception hierarchies, and layered MVC architecture.
- **Offline Reliability**: Rule-based matching works 100% offline without requiring an external AI API key.

---

## 2. Key Features by User Role

### A. Student Role
- **Account Registration & Login**: Role-based authentication with BCrypt password hashing.
- **Profile Management**: Maintain academic records, graduation year, contact details, and career objectives.
- **PDF Resume Upload & Text Extraction**: Upload PDF resumes; Apache PDFBox extracts plain text on a background JavaFX `Task`.
- **Automated Skill Discovery**: Word-boundary regex patterns and synonym dictionary map resume text to technical skills.
- **Skill Review & Correction**: Inspect detected skills in TableView, manually add new skills, or remove inaccurate entries.
- **Job Discovery & Search**: Filter jobs by keyword, location, employment type (Full-time, Internship, etc.), and experience level.
- **Transparent Match Percentage**: View real-time match scores ($(\text{Matched} / \text{Total}) \times 100$) before applying.
- **Skill Gap Analysis Dialog**: Dedicated visual breakdown of matched skills, missing required skills, additional candidate skills, and a targeted curriculum roadmap.
- **Application Workflow & Tracking**: Submit applications, prevent duplicate submissions, track status transitions, view evaluator notes, and export application history to CSV.

### B. Recruiter Role
- **Company Profile**: Enter company name, description, website, and talent partner designation.
- **Job Posting Management**: Create, edit, close, and reopen job listings with openings and deadlines.
- **Weighted Skill Requirements**: Attach required skills to job openings with importance weights (1.0 to 2.0) and mandatory flags.
- **Candidate Pipeline**: Filter applicants by job opening, search by candidate name/email, and sort by match percentage or applied date.
- **Candidate Evaluation Dialog**: Inspect full candidate profile, extracted resume text, skill overlap metrics, and evaluator notes.
- **Recruitment Lifecycle Actions**: Move candidates through valid stages (`SUBMITTED` -> `UNDER_REVIEW` -> `SHORTLISTED` -> `INTERVIEW` -> `SELECTED` or `REJECTED`).
- **Interactive Analytics**: Native JavaFX PieChart pipeline distribution chart on the recruiter dashboard.
- **Applicant Reports**: Export candidate pipelines to RFC 4180 compliant CSV files.

### C. Administrator Role
- **Platform Analytics**: Global KPI metrics (total students, recruiters, active jobs, applications) and native JavaFX lifecycle distribution chart.
- **User Governance**: Inspect all user accounts and activate or deactivate accounts with confirmation.
- **Job Moderation**: Audit all platform job postings and close/archive inappropriate listings.
- **Security Audit Logs**: Immutable audit log of logins, status transitions, and administrative operations.
- **CSV Data Exports**: Export complete user catalogs and job postings to CSV.

---

## 3. Technology Stack

| Component | Technology / Library | Version | Purpose |
| :--- | :--- | :---: | :--- |
| **Language** | Java SE | 17 / 21+ | Core language and runtime |
| **GUI Framework** | JavaFX (OpenJFX) | 17.0.10 | Modern desktop graphical interface |
| **GUI Theme** | JavaFX CSS | Custom | Modern enterprise typography, cards, and dark navy accents |
| **Database** | MySQL | 8.0+ / 26.x | Persistent relational storage (`intellihire_db`) |
| **Database Driver** | MySQL Connector/J | 8.3.0 | JDBC driver with parameterized queries |
| **PDF Extraction** | Apache PDFBox | 2.0.30 | Stream-based PDF plain text parsing |
| **Password Security**| jBCrypt | 0.4 | Salted BCrypt password hashing |
| **Chart Analytics** | JavaFX Charts | 17.0.10 | Native hardware-accelerated PieChart visualizations |
| **Testing** | JUnit 5 (Jupiter) | 5.10.2 | Automated unit test suite |
| **Build System** | Apache Maven | 3.9+ | Dependency management, JavaFX plugin, shaded fat JAR packaging |

---

## 4. Quick Start & Setup Instructions (macOS)

### Step 1: Open Project Directory
```bash
cd /Users/haricharan/Desktop/JAVA-PROJECT
```

### Step 2: Start MySQL & Load Schema
The project includes a ready-to-use script that launches an isolated MySQL instance on port **3307** (avoiding conflicts with default services) and loads the schema and sample seed data.

```bash
# Start MySQL on port 3307
./scripts/start_db.sh

# Initialize schema and seed data
mysql -u root -h 127.0.0.1 -P 3307 < database/schema.sql
mysql -u root -h 127.0.0.1 -P 3307 < database/seed.sql
```

*(Note: If your MySQL runs on standard port 3306, you can simply adjust `db.port=3306` in `src/main/resources/application.properties` or `.env`.)*

### Step 3: Run Automated Test Suite
```bash
mvn test
```
All unit and JavaFX initialization tests will run and pass, validating matching algorithms, JavaFX CSS resource loading, RFC 4180 CSV escaping, and input validation.

### Step 4: Run the JavaFX Application
You can run the application directly via the JavaFX Maven plugin:
```bash
mvn javafx:run
```
Or execute the standalone shaded fat JAR:
```bash
mvn package -DskipTests
java -jar target/intellihire-platform-1.0.0.jar
```

---

## 5. Pre-Provisioned Demo Test Credentials

To facilitate immediate testing by your professor and evaluators, the login screen includes **one-click demo login buttons**:

| Role | Email Address | Password | Account Details |
| :--- | :--- | :--- | :--- |
| **Student** | `student@university.edu` | `student123` | Alex Mercer (CS Student, 6 verified skills, 1 active application) |
| **Recruiter** | `recruiter@techcorp.com` | `recruiter123` | Sarah Jenkins (TechCorp Solutions, 3 active job listings) |
| **Administrator** | `admin@intellihire.com` | `admin123` | System Administrator (Full platform governance and audit log) |

---

## 6. Directory Structure

```text
IntelliHire/
├── pom.xml                               # Maven project configuration (JavaFX 17, Shade plugin)
├── README.md                             # Comprehensive project manual
├── .gitignore                            # Excludes credentials, build artifacts, resumes, reports
├── .env.example                          # Sample environment configuration
├── .env                                  # Local active runtime configuration
├── scripts/
│   └── start_db.sh                       # Quick-launch script for MySQL
├── database/
│   ├── schema.sql                        # Complete DDL relational schema definition
│   └── seed.sql                          # Comprehensive sample seed data
├── docs/
│   ├── project-overview.md               # Architecture and role matrices
│   ├── database-design.md                # ER diagram and table catalog
│   ├── java-concepts.md                  # Detailed mapping of all Java concepts
│   ├── testing.md                        # Unit tests and manual test cases
│   └── presentation-outline.md           # Slide-by-slide presentation outline
├── resumes/                              # Controlled local application storage for PDFs
│   └── .gitkeep
├── reports/                              # Output directory for exported CSV files
│   └── .gitkeep
└── src/
    ├── main/
    │   ├── java/com/intellihire/
    │   │   ├── AppLauncher.java          # Shaded fat JAR entrypoint
    │   │   ├── Main.java                 # JavaFX Application entrypoint & DB health check
    │   │   ├── config/                   # Multi-tier database configuration loaders
    │   │   ├── model/                    # Domain entities, enums, MatchResult DTO
    │   │   ├── dao/                      # Parameterized JDBC DAOs with transactions
    │   │   ├── service/                  # Business services (Matching, Resume, Auth, Reports)
    │   │   ├── util/                     # FileUtil, PasswordUtil, CsvExporter, ThreadPoolManager
    │   │   ├── exception/                # Custom exception hierarchy
    │   │   └── view/                     # JavaFX Views, Dialogs, Sidebar, and UITheme
    │   │       ├── UITheme.java          # Design system tokens, Alert helpers, badge factory
    │   │       ├── StatCard.java         # Metric KPI card component
    │   │       ├── NavigationSidebar.java# Role-based navigation sidebar with badge counter
    │   │       ├── NotificationDialog.java # Modal notification viewer
    │   │       ├── MainView.java         # Root BorderPane shell with dynamic view switcher
    │   │       ├── auth/                 # LoginView, RegistrationView
    │   │       ├── student/              # Student views (Dashboard, Profile, Resume, Jobs, Tracker)
    │   │       ├── recruiter/            # Recruiter views (Dashboard, Jobs, Candidates, Evaluation)
    │   │       └── admin/                # Admin views (Dashboard, Users, Jobs, AuditLog)
    │   └── resources/
    │       ├── application.properties    # Database configuration
    │       ├── application.properties.example
    │       └── css/
    │           └── style.css             # Enterprise JavaFX CSS design system
    └── test/
        └── java/com/intellihire/          # Automated JUnit 5 test suites (13/13 passing)
```

---

## 7. Implementation of Mandatory Academic Java Requirements

| Requirement | Implementation Detail | Source File References |
| :--- | :--- | :--- |
| **JavaFX GUI** | Modern desktop UI with Stage/Scene, `BorderPane`, `TableView`, `PieChart`, `ProgressBar`, `Dialog`, `FileChooser`, and JavaFX CSS design system. | `src/main/java/com/intellihire/view/...`, `style.css` |
| **JDBC & MySQL** | Centralized connection utility, 100% parameterized `PreparedStatement`, no string concatenation, try-with-resources. | `DatabaseConnectionManager.java`, `UserDAO.java`, `JobDAO.java` |
| **Transaction Control** | Atomic transactions for application creation and status transitions (`setAutoCommit(false)`, `commit()`, `rollback()`). | `ApplicationDAO.java`, `JobDAO.java` |
| **Multithreading** | `javafx.concurrent.Task` and `Platform.runLater` for non-blocking PDF text extraction and AI advice; bounded `ExecutorService` in `ThreadPoolManager`. | `ResumeManagementView.java`, `ThreadPoolManager.java` |
| **Collections Framework**| `ArrayList` & `ObservableList` for table row models; `HashSet` for $O(1)$ skill overlap matching; `HashMap` for synonym dictionaries & curricula; `Comparator` for ranking. | `JobMatchingService.java`, `SkillExtractionService.java` |
| **File I/O Streams** | Stream-based file copying with path traversal defense; RFC 4180 compliant CSV export with `BufferedWriter` and UTF-8 BOM. | `FileUtil.java`, `CsvExporter.java`, `ReportService.java` |
| **PDF Text Extraction** | Apache PDFBox stream parsing with detection of scanned/image-only PDFs. | `ResumeService.java` |
| **Exception Handling** | Custom exception hierarchy (`ValidationException`, `AuthenticationException`, `ResumeProcessingException`, `AuthorizationException`). | `src/main/java/com/intellihire/exception/...` |
| **Password Security** | Salted BCrypt password hashing (`BCrypt.hashpw`, `BCrypt.checkpw`). | `PasswordUtil.java` |
| **Offline Job Matching**| Deterministic calculation: $(\text{Matched} / \text{Total}) \times 100$ and weighted match; zero division prevention. | `JobMatchingService.java` |
| **Optional AI Service** | Gemini LLM integration for resume advice with explicit user consent and deterministic offline fallback. | `AIService.java` |

---

## 8. Known Limitations & Future Scope
- **Image-Only Resumes**: Apache PDFBox parses text-layer PDFs. For scanned, image-only resumes, an Optical Character Recognition (OCR) engine (such as Tesseract) would be required as a future enhancement.
- **Automated Email Dispatch**: Currently notifications are delivered via the in-app notification bell. Integrating JavaMail with SMTP can be configured in future revisions.
