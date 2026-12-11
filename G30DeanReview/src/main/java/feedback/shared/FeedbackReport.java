package feedback.shared;

import java.time.LocalDateTime;


 //Stores the details and current status of a feedback report.
 
public class FeedbackReport {
    private final String reportId;
    private final String title;
    private final String submittedBy;
    private ReportStatus status;
    private String deanComment;
    private LocalDateTime decisionDate;

    public FeedbackReport(String reportId, String title, String submittedBy) { //create a feedback report with the given details
        if (reportId == null || reportId.isBlank()) {                          //check whether the report ID is empty
            System.out.println("Report ID cannot be empty.");
        }
        if (title == null || title.isBlank()) {                                //check whether report title is empty
            System.out.println("Report title cannot be empty.");
        }
        if (submittedBy == null || submittedBy.isBlank()) {                    //check whether submitter name is empty
            System.out.println("Submitter cannot be empty.");
        }

        //assign values to instance variables
        this.reportId = reportId;
        this.title = title;
        this.submittedBy = submittedBy;
        this.status = ReportStatus.PENDING_APPROVAL;                           //set the initial status as pending approval
    }

    public String getReportId() {                                           
        return reportId;                  //returns the report Id
    }

    public String getTitle() {
        return title;                     //returns the title
    }

    public String getSubmittedBy() {
        return submittedBy;              //return the submittedBy
    }

    public ReportStatus getStatus() {
        return status;                     //returns the current report status 
    }

    public String getDeanComment() {
        return deanComment;               //returns the Dean's comment
    }

    public LocalDateTime getDecisionDate() {
        return decisionDate;              //returns the decision date
    }

    //marks the report as approved, store the dean's comment and records the current date and time
    public void markApproved(String comment) {
        this.status = ReportStatus.APPROVED;
        this.deanComment = comment;
        this.decisionDate = LocalDateTime.now();
    }

    //marks the report as rejected and stores the rejection comment and decision date
    public void markRejected(String comment) {
        this.status = ReportStatus.REJECTED;
        this.deanComment = comment;
        this.decisionDate = LocalDateTime.now();
    }

    //convert the report details into a readable string
    @Override
    public String toString() {
        return "FeedbackReport{"
                + "reportId='" + reportId 
                + ", title='" + title 
                + ", submittedBy='" + submittedBy 
                + ", status=" + status
                + '}';
    }
}
