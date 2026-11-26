# IntelliHire — Test Plan, Automated Test Cases, and Results

---

## 1. Automated Unit Test Suite Summary

The project includes an automated JUnit 5 test suite covering matching logic, validation rules, and file streaming.

Run tests using:
```bash
mvn test
```

### Test Execution Results:
```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.intellihire.util.ValidationUtilTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.intellihire.util.CsvExporterTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.intellihire.service.JobMatchingServiceTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Results:
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 2. Test Cases Specification

### Suite 1: `JobMatchingServiceTest`
| Test ID | Test Scenario | Inputs | Expected Output | Status |
| :--- | :--- | :--- | :--- | :---: |
| `TC-MATCH-01` | Candidate has all required skills | Candidate: Java, SQL, Git<br>Job: Java, SQL | Score: 100.0%, Missing: [], Additional: [Git] | **PASSED** |
| `TC-MATCH-02` | Candidate has partial skills | Candidate: Java, SQL, Python, Git<br>Job: Java, SQL, DSA, Git | Score: 75.0%, Missing: [DSA], Additional: [Python] | **PASSED** |
| `TC-MATCH-03` | Candidate has zero required skills | Candidate: HTML, CSS<br>Job: Java, SQL | Score: 0.0%, Missing: [Java, SQL], Recommendations provided | **PASSED** |
| `TC-MATCH-04` | Recruiter-weighted skill matching | Candidate: Java<br>Job: Java (Weight 2.0), SQL (Weight 1.0) | Basic: 50.0%, Weighted: 66.7% | **PASSED** |
| `TC-MATCH-05` | Job has zero required skills | Candidate: Java<br>Job: (No required skills) | Score: 100.0%, Division by zero avoided | **PASSED** |

### Suite 2: `ValidationUtilTest`
| Test ID | Test Scenario | Inputs | Expected Output | Status |
| :--- | :--- | :--- | :--- | :---: |
| `TC-VAL-01` | Valid email formats | `student@university.edu`, `john.doe+work@company.co.in` | Validates without exception | **PASSED** |
| `TC-VAL-02` | Invalid email formats | `not-an-email`, `missing@domain`, `""`, `null` | Throws `ValidationException` | **PASSED** |
| `TC-VAL-03` | Password length validation | `12345` (< 6 chars), `123456` (>= 6 chars) | Rejects short password, accepts valid | **PASSED** |
| `TC-VAL-04` | Graduation year boundaries | `1950`, `2050`, `2026` | Rejects out-of-range, accepts valid | **PASSED** |

### Suite 3: `CsvExporterTest`
| Test ID | Test Scenario | Inputs | Expected Output | Status |
| :--- | :--- | :--- | :--- | :---: |
| `TC-CSV-01` | RFC 4180 character escaping | String with commas, double quotes, and line breaks | Properly escaped and double-quoted | **PASSED** |
| `TC-CSV-02` | Complete CSV file stream export | Sample rows with headers to temp file | Generates valid UTF-8 file with BOM | **PASSED** |

---

## 3. Manual Functional Test Scenarios

### Authentication & Authorization
1. **Student Login**:
   - Enter `student@university.edu` / `student123`.
   - Result: Enters Student Dashboard with applicant statistics and customized job matches.
2. **Recruiter Login**:
   - Enter `recruiter@techcorp.com` / `recruiter123`.
   - Result: Enters Recruiter Dashboard with opening statistics, candidate pipeline chart, and applicant review table.
3. **Admin Login**:
   - Enter `admin@intellihire.com` / `admin123`.
   - Result: Enters Admin Console with user accounts moderation and system audit trail.

### Resume Upload & Skill Discovery
1. Click **Manage Resume & Skills** -> **Upload PDF Resume**.
2. Select any text-based PDF resume.
3. Result: Background `SwingWorker` parses PDF with Apache PDFBox, identifies technical skills with word-boundary matching, updates database, and refreshes skills table on the Event Dispatch Thread without UI freeze.

### Job Application Lifecycle
1. Student clicks **Apply Now** on an active job opening.
2. Result: Match score is recorded at submission time, application status is set to `SUBMITTED`, and in-app notifications are delivered to both candidate and recruiter.
3. Duplicate application check: Clicking apply again results in a friendly notification that the candidate has already applied.
4. Recruiter opens **Candidate Pipeline** -> selects candidate -> reviews extracted resume and skill gap -> transitions status to `SHORTLISTED` -> `INTERVIEW` -> `SELECTED`.
5. Candidate opens **My Applications** -> views chronological audit history timeline.
