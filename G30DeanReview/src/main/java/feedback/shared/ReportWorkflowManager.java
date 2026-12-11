package feedback.shared;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


 // Manages feedback reports and their approval workflow.
 
public class ReportWorkflowManager {
    private final List<FeedbackReport> reports = new ArrayList<>();  //create a list to store all feedback reports

    public void addReport(FeedbackReport report) {                   //add a new feedback report to the list
        if (report == null) {                                        //check whether report is null
            System.out.println("Report cannot be null.");
        }
        if (findById(report.getReportId()) != null) {               //check whether report ID is already exists
            System.out.println("A report with ID " + report.getReportId() + " already exists.");
        }
        reports.add(report);
    }

    public List<FeedbackReport> getAllReports() {
        return (new ArrayList<>(reports));                       //returns all feedback reports
    }

    public FeedbackReport findById(String reportId) {           //searches for a report using report ID
        for (FeedbackReport report : reports) {                 //check the each report in the list one by one
            if (report.getReportId().equals(reportId)) {       //If the Ids match return the report
                return report;
            }
        }
        return null;                                          //return null if no report is found
    }

    //approves a feedback report
    public void approveReport(FeedbackReport report, Dean dean, String comment) {
        validateDecision(report, dean);                      //validates the report and dean before approval
        if (!dean.canApprove()) {                            //check whether the dean has permission to approve reports
            System.out.println("This dean is not authorised to approve reports.");
        }
        report.markApproved(comment);                       //changes the report status to APPROVED and store the comment
    }

    //rejects a feedback report
    public void rejectReport(FeedbackReport report, Dean dean, String comment) {
        validateDecision(report, dean);                //validates the report and dean before approval
        if (!dean.canApprove()) {                      //check whether the dean has permission to reject reports
            System.out.println("This dean is not authorised to reject reports.");
        }
        if (comment == null || comment.isBlank()) {     //check whether the rejection comment is provided
            System.out.println("A comment is required to reject a report.");
        }
        report.markRejected(comment);                  //changes the report status to REJECTED and store the comment
    }

    //defines a private method to validation the decision
    private void validateDecision(FeedbackReport report, Dean dean) {
        if (report == null) {                        //checks whether the report exists
            System.out.println("Report was not found.");
        }
        if (dean == null) {                         //checks whether the dean object exists
            System.out.println("Dean was not provided.");
        }
        if (report.getStatus() != ReportStatus.PENDING_APPROVAL) {        //checks whether the report is still pending approval
            System.out.println("Report " + report.getReportId() + " is not pending approval.");
        }
    }
}
