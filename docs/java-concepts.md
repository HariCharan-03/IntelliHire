# IntelliHire — Java Concepts Implementation Reference

This document maps every core and advanced Java concept specified in the academic requirements directly to its implementation within the IntelliHire codebase.

---

## 1. Object-Oriented Programming (OOP) Principles
- **Encapsulation**:
  - Model classes (`User`, `StudentProfile`, `Job`, `Application`, `MatchResult`) maintain `private` fields accessible only through validated getters and setters.
  - State mutation on `ApplicationStatus` transitions is guarded by domain logic (`canTransitionTo(targetStatus)`).
- **Inheritance & Polymorphism**:
  - Custom exceptions (`ValidationException`, `AuthenticationException`, `ResumeProcessingException`) inherit from `java.lang.Exception`.
  - Swing views inherit from `javax.swing.JPanel`, `javax.swing.JFrame`, and `javax.swing.JDialog`.
  - Custom table models override `isCellEditable(int row, int col)`.
- **Abstraction & Layered Architecture**:
  - Separation between Presentation (`view`), Business Logic (`service`), Data Access (`dao`), and Persistence (`config`/`util`).

---

## 2. Collections Framework
The application uses the Java Collections Framework throughout:
1. **`java.util.ArrayList`**:
   - Stores job listings returned by queries (`JobDAO.findActiveJobs`).
   - Collects application records for student and recruiter pipelines (`ApplicationDAO.findByStudentId`).
   - Accumulates CSV report rows before streaming (`ReportService`).
2. **`java.util.HashSet`**:
   - In `JobMatchingService.calculateMatch()`: builds an $O(1)$ lookup set of normalized candidate skills (`Set<String> studentSkillSet = new HashSet<>()`).
   - In `SkillExtractionService.extractSkills()`: eliminates duplicate detected skill occurrences.
3. **`java.util.HashMap`**:
   - In `SkillExtractionService`: maps canonical skills to synonym variations (`Map<String, List<String>> SYNONYMS`).
   - In `JobMatchingService`: maintains educational curriculum mappings for missing skill roadmaps (`Map<String, List<String>> LEARNING_CURRICULUM`).
4. **`java.util.Collections.sort` & `java.util.Comparator`**:
   - Sorts recommended jobs descending by match score (`Double.compare(b.match().getBasicMatchScore(), a.match().getBasicMatchScore())`).
   - Sorts missing and matched skills alphabetically for clean UI chip rendering.

---

## 3. Multithreading & Concurrency
- **Swing Thread-Safety (Event Dispatch Thread)**:
  - All UI component creation and mutation occurs strictly on the EDT via `SwingUtilities.invokeLater(...)`.
- **`javax.swing.SwingWorker`**:
  - In `ResumeManagementPanel.processPdfInBackground()`: executes heavy Apache PDFBox file parsing and regex skill discovery on a background worker thread (`doInBackground()`) while displaying an indeterminate `JProgressBar`.
  - Once parsing completes, `done()` safely updates the UI table and labels on the EDT.
  - In `SkillGapAnalysisDialog` and `ResumeManagementPanel`: background workers handle external AI API HTTP requests without freezing the window.
- **`java.util.concurrent.ExecutorService`**:
  - In `ThreadPoolManager`: manages a bounded fixed thread pool of 4 worker threads (`Executors.newFixedThreadPool(4)`) using a custom `ThreadFactory` that names threads `IntelliHire-Worker-X` and sets daemon status.
  - Registers a JVM shutdown hook (`Runtime.getRuntime().addShutdownHook(...)`) to guarantee graceful shutdown.

---

## 4. Java I/O Streams and File Handling
- **Stream-Based File Upload**:
  - In `FileUtil.copyResumeToStorage()`: uses `FileInputStream` and `FileOutputStream` with an 8192-byte buffer inside try-with-resources to copy user PDFs to application storage.
  - Defends against path traversal attacks by normalizing paths and validating against canonical directory roots.
- **Apache PDFBox Integration**:
  - In `ResumeService`: opens document streams via `PDDocument.load(file)`, processes text layout using `PDFTextStripper`, and closes document resources.
- **RFC 4180 Compliant CSV Export**:
  - In `CsvExporter`: writes report streams using `FileOutputStream`, `OutputStreamWriter` (UTF-8 with Byte Order Mark for Excel compatibility), and `BufferedWriter`.
  - Implements character escaping for commas, double quotes, and line breaks.

---

## 5. JDBC and Relational Database Connectivity
- **Centralized Connection Management**:
  - `DatabaseConnectionManager.getConnection()` loads `com.mysql.cj.jdbc.Driver` and creates connections from centralized configuration (`DatabaseConfig`).
- **SQL Injection Prevention**:
  - 100% of queries across all DAOs (`UserDAO`, `JobDAO`, `ApplicationDAO`, etc.) use parameterized `PreparedStatement`.
  - String concatenation for SQL queries is strictly avoided.
- **Transaction Management**:
  - In `JobDAO.createJob()`: atomic transaction creates the job and executes batch inserts for `job_required_skills`.
  - In `ApplicationDAO.updateApplicationStatus()`: atomic transaction updates application status and records an immutable log in `application_status_history`.
  - Rolls back cleanly on failure using `DatabaseConnectionManager.rollbackQuietly(conn)`.
- **Resource Management**:
  - All database resources (`Connection`, `PreparedStatement`, `ResultSet`) are enclosed in try-with-resources blocks.

---

## 6. Exception Handling Strategy
- **Custom Application Exceptions**:
  - `ValidationException`: for user form input and constraint violations.
  - `AuthenticationException`: for failed credentials, unregistered emails, or deactivated accounts.
  - `AuthorizationException`: for illegal cross-role access (e.g. recruiter trying to edit another recruiter's job).
  - `ResumeProcessingException`: for corrupted, encrypted, empty, or scanned image-only PDF files.
  - `DatabaseException`: unchecked runtime wrapper for SQLExceptions.
- **Graceful Error Presentation**:
  - Stack traces are logged to developer logs while end-users receive clear, actionable Swing dialog messages.

---

## 7. Event Handling & Swing GUI
- Uses standard Swing/AWT event listeners:
  - `ActionListener`: responds to buttons, search filters, and dialog triggers.
  - `ItemListener` & `ChangeListener`: responds to combo box selections and tab changes.
- Responsive resizing using appropriate layouts (`BorderLayout`, `GridBagLayout`, `GridLayout`, `BoxLayout`, `FlowLayout`, `CardLayout`).
