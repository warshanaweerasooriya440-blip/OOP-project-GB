package com.feedback.admin.domain;

import com.feedback.admin.common.Common.IdGenerator;
import com.feedback.admin.common.Common.Rules;
import com.feedback.admin.common.Common.SessionStateException;
import com.feedback.admin.common.Common.ValidationException;
import com.feedback.admin.stub.Stubs.Questions;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * All domain classes of the Admin Panel: modules, LICs, semesters, feedback sessions, access code batches and alerts.
 * Each class is a public static nested class, so its name did not change.
 */
public final class Domain {
    private Domain() { }

    /** One course module, for example EC1022. A module is deactivated instead of deleted. */
    public static final class Module {
        private final String code;
        private String name;
        private int level;
        private boolean active = true;

        public Module(String code, String name, int level) {
            if (code == null || !Rules.MODULE_CODE.matcher(code).matches()) {
                throw new ValidationException("Module code must look like EC1022");
            }
            this.code = code;
            setName(name);
            setLevel(level);
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public int getLevel() { return level; }

        public void setName(String name) {
            if (Rules.blank(name) || name.length() > Rules.MAX_NAME) {
                throw new ValidationException("Module name is required (max " + Rules.MAX_NAME + " characters)");
            }
            this.name = name.trim();
        }

        public void setLevel(int level) {
            if (level < Rules.MIN_LEVEL || level > Rules.MAX_LEVEL) {
                throw new ValidationException("Level must be between " + Rules.MIN_LEVEL + " and " + Rules.MAX_LEVEL);
            }
            this.level = level;
        }

        public void deactivate() { active = false; }
        public boolean isActive() { return active; }
    }

    /**
     * Lecturer in Charge. In the B1 UML this class belongs to G8. Here it also carries the
     * e-mail address and the active flag that the Admin Panel and the e-mail service need.
     */
    public static final class LIC {
        private final String userId;
        private String name;
        private String email;
        private boolean active = true;

        public LIC(String userId, String name, String email) {
            this.userId = userId;
            setName(name);
            updateEmail(email);
        }

        public String getUserId() { return userId; }
        public String getName() { return name; }
        public String getEmail() { return email; }

        public void setName(String name) {
            if (Rules.blank(name) || name.length() > Rules.MAX_NAME) {
                throw new ValidationException(
                        "LIC name is required (max " + Rules.MAX_NAME + " characters)");
            }
            this.name = name.trim();
        }

        public void updateEmail(String email) {
            if (email == null || !Rules.EMAIL.matcher(email.trim()).matches()) {
                throw new ValidationException("LIC e-mail is not valid");
            }
            this.email = email.trim();
        }

        public void deactivate() { active = false; }
        public boolean isActive() { return active; }
    }

    /** One academic semester, for example "2026 Semester 1". */
    public static final class Semester {
        private final int year;
        private final int semesterNumber;
        private final String label;

        public Semester(int year, int semesterNumber) {
            if (year < 2000 || year > 2100) {
                throw new ValidationException("Year must be between 2000 and 2100");
            }
            if (semesterNumber < 1 || semesterNumber > 2) {
                throw new ValidationException("Semester number must be 1 or 2");
            }
            this.year = year;
            this.semesterNumber = semesterNumber;
            this.label = year + " Semester " + semesterNumber;
        }

        public int getYear() { return year; }
        public int getSemesterNumber() { return semesterNumber; }
        public String getLabel() { return label; }
    }

    /** Life cycle of a feedback session: SCHEDULED, then OPEN, then CLOSED. */
    public enum SessionStatus { SCHEDULED, OPEN, CLOSED }

    /** One feedback session for a module in a semester. Moves SCHEDULED, OPEN, CLOSED. */
    public static final class FeedbackSession {
        private final String sessionId;
        private final Module module;
        private final Semester semester;
        private final String licId;
        private LocalDate openDate;
        private LocalDate closeDate;
        private int enrolmentCount;
        private int minResponseThreshold;
        private final List<String> questionIds = new ArrayList<>();
        private SessionStatus status = SessionStatus.SCHEDULED;

        public FeedbackSession(Module module, Semester semester, String licId,
                               LocalDate openDate, LocalDate closeDate,
                               int enrolmentCount, int minResponseThreshold) {
            if (module == null || semester == null) {
                throw new ValidationException("Module and semester are required");
            }
            if (licId == null || licId.isBlank()) {
                throw new ValidationException("LIC id is required");
            }
            checkSetup(openDate, closeDate, enrolmentCount, minResponseThreshold);
            this.sessionId = IdGenerator.next("SES");
            this.module = module;
            this.semester = semester;
            this.licId = licId;
            this.openDate = openDate;
            this.closeDate = closeDate;
            this.enrolmentCount = enrolmentCount;
            this.minResponseThreshold = minResponseThreshold;
        }

        /** The checks shared by the constructor and reschedule(). */
        private static void checkSetup(LocalDate open, LocalDate close, int enrolment, int threshold) {
            if (open == null || close == null || !close.isAfter(open)) {
                throw new ValidationException("Close date must be after open date");
            }
            if (enrolment < 1) {
                throw new ValidationException("Enrolment count must be at least 1");
            }
            if (threshold < 1 || threshold > enrolment) {
                throw new ValidationException(
                        "Minimum response threshold must be between 1 and the enrolment count");
            }
        }

        /** Opens the session. It needs at least one question. */
        public void open() {
            if (status != SessionStatus.SCHEDULED) {
                throw new SessionStateException(
                        "Only a SCHEDULED session can be opened (now " + status + ")");
            }
            if (questionIds.isEmpty()) {
                throw new SessionStateException("Assign questions before opening the session");
            }
            status = SessionStatus.OPEN;
        }

        /** Closes the session (also allowed before it opens, FR9). This cannot be undone. */
        public void close() {
            if (status == SessionStatus.CLOSED) {
                throw new SessionStateException("Session " + sessionId + " is already closed");
            }
            status = SessionStatus.CLOSED;
        }

        /** @return true while the session has not opened yet, so its setup can still change. */
        public boolean isEditable() { return status == SessionStatus.SCHEDULED; }

        /** Changes dates, enrolment and threshold together, only while SCHEDULED. */
        public void reschedule(LocalDate open, LocalDate close, int enrolment, int threshold) {
            requireEditable("The setup can only change");
            checkSetup(open, close, enrolment, threshold);
            this.openDate = open;
            this.closeDate = close;
            this.enrolmentCount = enrolment;
            this.minResponseThreshold = threshold;
        }

        public void assignQuestions(List<String> ids) {
            requireEditable("Questions can only change");
            if (ids == null || ids.isEmpty()) {
                throw new ValidationException("At least one question is required");
            }
            questionIds.clear();
            questionIds.addAll(new LinkedHashSet<>(ids));
        }

        private void requireEditable(String what) {
            if (!isEditable()) {
                throw new SessionStateException(what + " while the session is SCHEDULED (now " + status + ")");
            }
        }

        public String getSessionId() { return sessionId; }
        public Module getModule() { return module; }
        public Semester getSemester() { return semester; }
        public String getLicId() { return licId; }
        public LocalDate getOpenDate() { return openDate; }
        public LocalDate getCloseDate() { return closeDate; }
        public int getEnrolmentCount() { return enrolmentCount; }
        public int getMinResponseThreshold() { return minResponseThreshold; }
        public SessionStatus getStatus() { return status; }
        public List<String> getQuestionIds() { return List.copyOf(questionIds); }
    }

    /** The access codes made for one session. The plain codes are shown to the Administrator once. */
    public static final class AccessCodeBatch {
        private final String sessionId;
        private final int totalCodes;
        private final List<String> plainCodes;

        public AccessCodeBatch(String sessionId, List<String> plainCodes) {
            if (sessionId == null || sessionId.isBlank()) {
                throw new ValidationException("Session id is required");
            }
            if (plainCodes == null || plainCodes.isEmpty()) {
                throw new ValidationException("A batch needs at least one code");
            }
            if (new HashSet<>(plainCodes).size() != plainCodes.size()) {
                throw new ValidationException("Access codes in a batch must be unique");
            }
            this.sessionId = sessionId;
            this.plainCodes = List.copyOf(plainCodes);
            this.totalCodes = this.plainCodes.size();
        }

        public String getSessionId() { return sessionId; }
        public int getTotalCodes() { return totalCodes; }
        public List<String> getPlainCodes() { return plainCodes; }

            /** Never prints the codes, so they cannot leak into logs. */
        @Override
        public String toString() {
            return "AccessCodeBatch[session=" + sessionId + ", codes=" + totalCodes + "]";
        }
    }

    /** Counts of access codes for a session. It never shows who used a code or when. */
    public static final class CodeSummary {
        private final int total;
        private final int used;

        public CodeSummary(int total, int used) {
            this.total = total;
            this.used = used;
        }

        public int getTotal() { return total; }
        public int getUsed() { return used; }
        public int getUnused() { return total - used; }
    }

    /** Kinds of alerts shown to the Administrator. */
    public enum AlertType { LOW_RESPONSES, EMAIL_FAILURE }

    /** A notice for the Administrator, for example too few responses or a failed e-mail. */
    public static final class Alert {
        private final String alertId;
        private final AlertType type;
        private final String message;
        private final LocalDate createdDate;

        public Alert(AlertType type, String message) {
            if (type == null) {
                throw new ValidationException("Alert type is required");
            }
            if (Rules.blank(message)) {
                throw new ValidationException("Alert message is required");
            }
            this.alertId = IdGenerator.next("ALT");
            this.type = type;
            this.message = message.trim();
            this.createdDate = LocalDate.now();
        }

        public String getAlertId() { return alertId; }
        public AlertType getType() { return type; }
        public String getMessage() { return message; }
        public LocalDate getCreatedDate() { return createdDate; }
    }
}
