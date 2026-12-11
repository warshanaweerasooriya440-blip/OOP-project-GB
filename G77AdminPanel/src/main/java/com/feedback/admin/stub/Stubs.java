package com.feedback.admin.stub;

import java.util.List;

/**
 * STAND-INS for classes owned by G8 (the Questions family), so this project compiles on its own. Replace them with G8's classes when we integrate.
 * Each class is a public static nested class, so its name did not change.
 */
public final class Stubs {
    private Stubs() { }

    /**
     * STAND-IN for G8's abstract Questions class, so this project compiles on its own.
     * Replace it with G8's class when we integrate.
     */
    public static abstract class Questions {
        protected final String id;
        protected final String question;
        protected final boolean compulsory;
        protected final String sectionType;
        protected boolean active = true;

        protected Questions(String id, String question, boolean compulsory, String sectionType) {
            this.id = id;
            this.question = question;
            this.compulsory = compulsory;
            this.sectionType = sectionType;
        }

        /** @return true if the answer is acceptable for this kind of question. */
        public abstract boolean Validate_Ans(String answer);

        public String getId() { return id; }
        public String getQuestion() { return question; }
        public boolean isCompulsory() { return compulsory; }
        public String getSectionType() { return sectionType; }
        public boolean isActive() { return active; }

        /** Stops new sessions using the question; old results stay valid. */
        public void deactivate() { active = false; }
    }

    /** STAND-IN for G8's rating question: the answer is a whole number from 1 to 5. */
    public static class Rate_type_question extends Questions {

        public Rate_type_question(String id, String question, boolean compulsory, String sectionType) {
            super(id, question, compulsory, sectionType);
        }

        @Override
        public boolean Validate_Ans(String answer) {
            try {
                int rating = Integer.parseInt(answer.trim());
                return rating >= 1 && rating <= 5;
            } catch (RuntimeException e) {
                return false;
            }
        }
    }

    /** STAND-IN for G8's multiple-choice question: the answer is a letter a, b, c ... */
    public static class MCQ extends Questions {
        private final List<String> options;

        public MCQ(String id, String question, boolean compulsory, String sectionType,
                   List<String> options) {
            super(id, question, compulsory, sectionType);
            this.options = List.copyOf(options);
        }

        public List<String> getOptions() { return options; }

        @Override
        public boolean Validate_Ans(String answer) {
            if (answer == null || answer.trim().length() != 1) {
                return false;
            }
            int index = Character.toLowerCase(answer.trim().charAt(0)) - 'a';
            return index >= 0 && index < options.size();
        }
    }

    /** STAND-IN for G8's free-text question: the answer length is limited. */
    public static class Text_Question extends Questions {
        private final int maxLength;

        public Text_Question(String id, String question, boolean compulsory, String sectionType,
                             int maxLength) {
            super(id, question, compulsory, sectionType);
            this.maxLength = maxLength;
        }

        public int getMaxLength() { return maxLength; }

        @Override
        public boolean Validate_Ans(String answer) {
            if (answer == null || answer.isBlank()) {
                return !compulsory;
            }
            return answer.length() <= maxLength;
        }
    }

    /** STAND-IN for G56's ReportStatus. */
    public enum ReportStatus { DRAFT, PENDING_APPROVAL, APPROVED, REJECTED }

    /** STAND-IN for G56's FeedbackReport, so the Admin Panel can list and resubmit reports. */
    public static class FeedbackReport {
        private final String reportId;
        private final String fileName;
        private ReportStatus status;
        private final String rejectionComment;

        public FeedbackReport(String reportId, String fileName, ReportStatus status,
                              String rejectionComment) {
            this.reportId = reportId;
            this.fileName = fileName;
            this.status = status;
            this.rejectionComment = rejectionComment;
        }

        public String getReportId() { return reportId; }
        public String getFileName() { return fileName; }
        public ReportStatus getStatus() { return status; }
        public void setStatus(ReportStatus status) { this.status = status; }
        public String getRejectionComment() { return rejectionComment; }
    }

    /** Link to G45's report generator: asks it to build a rejected report again. */
    @FunctionalInterface
    public interface ReportRegenerator {
        void regenerate(String reportId);
    }

    /** STAND-IN that only prints. Replace it with a call to G45's ReportService.regenerate. */
    public static class StubReportRegenerator implements ReportRegenerator {
        @Override
        public void regenerate(String reportId) {
            System.out.println("[stub] G45 would regenerate report " + reportId);
        }
    }

    /** STAND-IN for G71's DeliveryStatus. */
    public enum DeliveryStatus { SENT, FAILED, RETRYING }

    /** STAND-IN for G71's EmailDelivery. The Admin Panel only reads it (FR22). */
    public static class EmailDelivery {
        private final String reportId;
        private final DeliveryStatus status;
        private final int retryCount;

        public EmailDelivery(String reportId, DeliveryStatus status, int retryCount) {
            this.reportId = reportId;
            this.status = status;
            this.retryCount = retryCount;
        }

        public String getReportId() { return reportId; }
        public DeliveryStatus getStatus() { return status; }
        public int getRetryCount() { return retryCount; }
    }
}
