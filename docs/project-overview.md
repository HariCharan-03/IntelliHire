# IntelliHire — AI-Powered Recruitment and Job Matching Platform
## Academic Project Documentation: Project Overview & Architecture

---

### 1. Abstract
**IntelliHire** is an enterprise-grade desktop recruitment and intelligent candidate-matching platform built using **Java 17/21, Swing, and MySQL**. The platform bridges the divide between student candidates and recruiters by providing deterministic, transparent skill matching, automated PDF resume parsing using Apache PDFBox, targeted skill gap analysis with actionable learning roadmaps, and full recruitment lifecycle tracking (from initial application to selection or rejection). The application demonstrates core and advanced Java software engineering principles including Model-View-Controller (MVC) architecture, Data Access Object (DAO) patterns, multithreaded background processing (`SwingWorker` and `ThreadPoolManager`), the Java Collections Framework, and Java I/O Streams with RFC 4180 CSV reporting.

---

### 2. Problem Statement & Limitations of Existing Systems
Traditional campus recruitment systems and basic web job portals often suffer from:
1. **Opaque Black-Box Screening**: Candidates are rejected without insight into why their profile fell short or what competencies were lacking.
2. **Brittle Keyword Search**: Basic portals match substrings arbitrarily (e.g. searching for "C" matches "CAT" or "Java" matches "JavaScript"), leading to high false-positive rates.
3. **Absence of Actionable Roadmaps**: Candidates are not provided curriculum recommendations to close their technical gaps.
4. **Disjointed Application Lifecycles**: Application statuses are frequently unmonitored or stored in un-audited tables without historical stage records.

---

### 3. Proposed System
IntelliHire overcomes these limitations through:
- **Transparent Rule-Based Job Matching**: Calculates clear percentage overlap:
  $$\text{Match Percentage} = \left(\frac{\text{Number of Matched Required Skills}}{\text{Total Number of Required Skills}}\right) \times 100$$
  alongside recruiter-weighted scoring without misleading AI claims.
- **Automated Resume Text & Skill Extraction**: Parses text-based PDF resumes through Apache PDFBox with boundary-safe regex patterns and synonym dictionary mapping.
- **Dedicated Skill Gap Analysis**: Categorizes matching, missing, and additional candidate skills while providing curated learning suggestions.
- **Full Role-Based Workflows**: Tailored, professional interfaces for Students, Corporate Recruiters, and System Administrators.
- **Reliable Persistence**: Direct JDBC connection to MySQL with transaction management and audit logging.

---

### 4. System Architecture (Layered MVC & DAO)

```
+-------------------------------------------------------------------------+
|                              VIEW LAYER                                 |
|  (Swing / AWT with FlatLaf Theme: LoginFrame, MainFrame, Panels, Cards) |
+-------------------------------------------------------------------------+
                                    |
                                    v
+-------------------------------------------------------------------------+
|                           CONTROLLER LAYER                              |
|           (Swing Event Dispatch Thread, ActionListeners, Workers)       |
+-------------------------------------------------------------------------+
                                    |
                                    v
+-------------------------------------------------------------------------+
|                            SERVICE LAYER                                |
|  - AuthService           - ResumeService         - SkillExtraction     |
|  - JobMatchingService    - JobService            - ApplicationService  |
|  - NotificationService   - ReportService         - AIService (Optional)|
+-------------------------------------------------------------------------+
                                    |
                                    v
+-------------------------------------------------------------------------+
|                              DAO LAYER                                  |
|  (UserDAO, StudentProfileDAO, RecruiterProfileDAO, JobDAO, ResumeDAO,   |
|   SkillDAO, ApplicationDAO, NotificationDAO, AuditLogDAO)               |
+-------------------------------------------------------------------------+
                                    |
                                    v
+-------------------------------------------------------------------------+
|                           DATABASE LAYER                                |
|             (MySQL: intellihire_db via JDBC PreparedStatement)          |
+-------------------------------------------------------------------------+
```

---

### 5. Role-Based Capabilities Matrix

| Feature | Student | Recruiter | Administrator |
| :--- | :---: | :---: | :---: |
| Account Registration & Login | Yes | Yes | Pre-provisioned |
| Profile & Career Bio Management | Yes | Yes | — |
| PDF Resume Upload & Parsing | Yes | — | — |
| Review & Correct Extracted Skills | Yes | — | — |
| Job Search & Attribute Filtering | Yes | Yes (Own) | All Jobs |
| Job Match % & Skill Gap Roadmap | Yes | Yes | — |
| Submit Job Applications | Yes | — | — |
| Track Status History Timeline | Yes | Yes | Yes |
| Post, Edit, and Close Jobs | — | Yes | Close/Moderate |
| Evaluate Applicants & Pipeline | — | Yes | — |
| Shortlist, Interview, Select, Reject | — | Yes | — |
| User Account Activation / Deactivation | — | — | Yes |
| System Audit Trail Inspection | — | — | Yes |
| CSV Reporting & Data Export | Yes | Yes | Yes |
