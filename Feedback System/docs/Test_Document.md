# Test Document — Anonymous Student Feedback System

**Module:** EC2493 Object Oriented Programming  
**Project:** Anonymous Student Feedback System  
**Document:** Deliverable 4 — Test Plan, Test Cases, Results & Coverage Notes  

---

## 1. Test Plan

### 1.1 Objectives
Verify that all functional and non-functional requirements work reliably across modules:
* **G9 (Analysis Engine):** Accurate statistical calculations (mean, median, mode, population standard deviation, percentage distribution, section/overall scores, response rate) and safe handling of empty inputs (`noResponseException`).
* **G18 (Database):** Reading and writing anonymous responses in `G18_learning.db` without linking responses to student identities or access codes.
* **G19 (Threshold & Comments):** Enforcing the minimum response threshold (`>= 5`) and summarizing text comments.
* **G8 / Anonymity & G69 (Feedback Collection):** Single-use access code validation, duplicate/fake/expired code rejection, and web form submission.
* **G45 (Report Generator):** Formatting and saving the analysis report to `reports/`.
* **G56 & G30 (Security & Dean Workflow):** Salted password hashing, role-based access control, status transitions (`DRAFT -> PENDING_APPROVAL -> APPROVED`), and audit logging.
* **G71 (Email Service):** Blocking unapproved reports, sending approved reports, retry policy on failure, and raising `EMAIL_FAILURE` alerts.

### 1.2 Test Environment & Tools
* **Language & Build:** Java 21 (Maven, `pom.xml` with `spring-boot-starter-parent` 3.3.5)
* **Unit Testing Framework:** JUnit 5 (`org.junit.jupiter`)
* **Database:** SQLite (`sqlite-jdbc` 3.46.1.3) with `src/main/resources/G18_learning.db`
* **Email Testing:** Mock `NotificationService` (`EmailDeliveryDemo`) without real SMTP credentials

---

## 2. Unit Test Cases (G9 — `RatingAnalysisTest.java`)

**Test File:** `src/test/java/com/feedback/analysis/RatingAnalysisTest.java`  
**Class Under Test:** `com.feedback.analysis.RatingAnalysis`

| Test ID | Test Method | Input Data | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **UT-01** | `testMean()` | `[5, 4, 3, 4, 4]` | `4.0` | **PASS** |
| **UT-02** | `testMedianOddCase()` | `[1, 3, 5]` | `3.0` | **PASS** |
| **UT-03** | `testMedianEvenCase()` | `[1, 3, 4, 6]` | `3.5` | **PASS** |
| **UT-04** | `testStDev()` | `[5, 5, 5, 5]` | `0.0` | **PASS** |
| **UT-05** | `testEmptyException()` | `[]` (empty list) | Throws `noResponseException` | **PASS** |

---

## 3. System & Integration Test Cases

| Test ID | Module / Flow | Test File / Entry Point | Test Scenario & Observed Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **IT-01** | **End-to-End Pipeline** (`G19 -> G9 -> G45 -> G56`) | `FeedbackSystem.java` | Loaded 40 sample ratings (`sampleGenerator.Q1Ratings()`). G19 threshold passed (`40 >= 5`), 5 comments analyzed (3 Pos, 2 Neu, 0 Neg). G9 computed Response Rate `80.00%`, Overall Score `4.20 / 5.0`, Q1 Mean `4.20`, Median `5.00`, Mode `5`, StdDev `1.21`, Distribution `{1=5.0, 2=7.5, 3=12.5, 4=12.5, 5=62.5}`, Grade Mode `A`. G45 saved `reports\EC1022_2026S2_Kulasekere_2026-12-15.txt`. G56 transitioned `DRAFT -> PENDING_APPROVAL -> APPROVED` and logged `A01` and `D01` in `AuditLogService`. | **PASS** |
| **IT-02** | **SQLite Database Integration** (`G18 -> G19 -> G9`) | `FeedbackDatabaseRepository.java` | Connected to `src/main/resources/G18_learning.db`, loaded Session `S001` (`40` enrolled, `30` responses). G19 analyzed 30 comments. G9 computed Response Rate `75.00%`, Overall Score `3.00 / 5.0`, `Q001` Mean `3.00`, Median `3.00`, Mode `1`, StdDev `1.53`, `Q002` Mode `Tutorials`. | **PASS** |
| **IT-03** | **Anonymity & Threshold** (`G8 / Anonymity`) | `Anonymity_final.java` | Generated 5 codes; accepted Student 1 once; rejected reusing the same code; rejected fake and expired codes; refused report at `1 < 5` responses; accepted 5 shuffled submissions under random UUIDs. | **PASS** |
| **IT-04** | **Email Delivery & Retries** (`G71`) | `EmailDeliveryDemo.java` | Blocked unapproved `RPT-PENDING` (`false`); delivered `RPT-APPROVED` to `kulasekere@sliit.lk` with status `SENT`; retried 3 times on mock SMTP failure, marked `FAILED`, and raised `EMAIL_FAILURE` alert. | **PASS** |
| **IT-05** | **Student Feedback Form** (`G69`) | `g69/Demo.java` | Validated single-use access code, loaded form `EC1022`, and stored 1 anonymous response (`BUILD SUCCESS`). | **PASS** |
| **IT-06** | **Admin Web Panel & Live Form** (`G77 + G18 + G9 + G56`) | `AdminWebApp.java` | Started Spring Boot on port `8080`. Verified QR code & session link (`http://localhost:8080/feedback?session=SES-0001`), staff login gate (`/login`), and student submission without login. | **PASS** |

---

## 4. Code Coverage Note (Section 6)
* Section 6 requires **at least 60% line coverage** of the service and analysis layers using JaCoCo.
* **To generate the JaCoCo HTML report before final ZIP export:** add `jacoco-maven-plugin` to `pom.xml` and run `mvn test` (report is generated at `target/site/jacoco/index.html` to include in the final PDF/ZIP).
