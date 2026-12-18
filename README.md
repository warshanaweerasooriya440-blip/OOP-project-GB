# Anonymous Student Feedback System (Company B)

**Module:** EC2493 Object Oriented Programming — Semester Project  
**Tech Stack:** Java 21, Maven, Spring Boot 3.3.5 (Web, Thymeleaf, Mail), SQLite (`sqlite-jdbc`), ZXing QR, JUnit 5, JaCoCo  

---

## 1. Prerequisites & Build
* **Java 21+** and **Maven** (or Apache NetBeans)
* Build and run unit tests (generates JaCoCo report at `target/site/jacoco/index.html`):
  ```bash
  mvn clean test
  ```

---

## 2. How to Run

### A. Web Application (Admin Panel, Student QR Form & Dean Portal)
Run `com.feedback.admin.web.AdminWebApp` in NetBeans (or `mvn spring-boot:run -Dstart-class=com.feedback.admin.web.AdminWebApp`).
* **Staff Login:** `http://localhost:8080/login`
* **Admin Panel:** `http://localhost:8080/` *(requires Admin login)*
* **Dean Review Portal:** `http://localhost:8080/dean` *(requires Dean login)*
* **Student Feedback Form:** `http://localhost:8080/feedback?session=SES-0001` *(open without login per FR23; saves to `src/main/resources/G18_learning.db` and shows live G9 statistics)*

### B. End-to-End Console Pipeline
Run `com.mycompany.feedbacksystem.FeedbackSystem` (`F6` in NetBeans):
* Runs `sampleGenerator` (40 responses) → G19 threshold & comment analysis → G9 `AnalysisEngine` → G45 `ReportService` (saves `.txt` report to `reports/`) → G56 `ReportWorkflowManager` & `AuditLogService`.

### C. Individual Module Demos
* **SQLite Database + G9/G19:** `com.feedback.database.FeedbackDatabaseRepository`
* **Anonymity & Single-Use Codes:** `com.feedback.anonymity.Anonymity_final`
* **Email Delivery (Mock SMTP):** `com.feedback.email.EmailDeliveryDemo`
* **Dean Review Console Demo:** `com.mycompany.worksheet.g30.WorksheetG30`
* **Security & Login Checks:** `demo.LoginMain`

---

## 3. Configuration & Default Test Accounts

### Default Staff Accounts (Salted Hash via G56 `SecurityService`)
| Role | Email | Password | Portal |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin@sliit.lk` | `AdminPass123!` | `/` |
| **Dean** | `dean@sliit.lk` | `DeanPass123!` | `/dean` |

### Configuration Files
* **Database:** `src/main/resources/G18_learning.db` (schema & sample SQL in `src/main/resources/G18_Feedback_Clean.sql`)
* **Email:** `src/main/resources/email.properties` *(uses placeholder/sandbox SMTP settings — never commit real credentials)*
* **Web Server:** `src/main/resources/application.properties`

---

## 4. Sample Data Scripts (Deliverable 8)
* **Java (40 anonymous rating responses):** `src/main/java/com/feedback/analysis/sampleGenerator.java`
* **SQLite (30 anonymous responses & 40 access codes):** `src/main/resources/G18_Feedback_Clean.sql`
