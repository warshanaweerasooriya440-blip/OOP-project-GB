package feedback.dean;

import feedback.shared.Dean;
import feedback.shared.FeedbackReport;
import feedback.shared.ReportStatus;
import feedback.shared.ReportWorkflowManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


 //Handles the dean's review, approval and rejection of feedback reports.
 
public class DeanReviewController {
    private final Dean dean;
    private final ReportWorkflowManager workflowManager;
    private final ApprovalEventPublisher publisher;
    private final List<ApprovalDecision> decisions = new ArrayList<>();

    public DeanReviewController(Dean dean,ReportWorkflowManager workflowManager,ApprovalEventPublisher publisher){
        if (dean == null || workflowManager == null || publisher == null) {  //check whether any required object is null
            System.out.println("Controller dependencies cannot be null.");
        }
        this.dean = dean;                               //assign the received objects to instance variables
        this.workflowManager = workflowManager;
        this.publisher = publisher;
    }

    public List<FeedbackReport> listPendingReports() {         //get all reports waiting for dean's approval
        List<FeedbackReport> pending = new ArrayList<>();      //create an empty list to store pending reports
        for (FeedbackReport report : workflowManager.getAllReports()) {   //check all reports in the workflow manager
            if (report.getStatus() == ReportStatus.PENDING_APPROVAL) {    //check whether the report is waiting for approval 
                pending.add(report);                                     //add the pending report to the list
            }
        }
        return pending;
    }

    //Reads a report PDF from the reports folder.
    //byte[]=byte array
    //The data in the pdf file is obtained as bytes 
    //throws IOException = to indicate that a file reading error may occur, and the calling method is responsible for handling it.
    public byte[] viewReport(String reportId) throws IOException {
        FeedbackReport report = workflowManager.findById(reportId);  //Check whether the report is exist
        if (report == null) {                                        //if report not found
            System.out.println("Report not found");                // Print a Report not found message
            return null;
            // null = A case where an objects is not referenced
        }

        Path pdfPath = Path.of("reports", reportId + ".pdf");   //Create the location of the pdf file
        if (!Files.exists(pdfPath)) {
            System.out.println("PDF file does not exist: " + pdfPath);
        }
        return Files.readAllBytes(pdfPath);
    }

    public void approve(String reportId, String comment) {
        FeedbackReport report = getPendingReport(reportId);
        workflowManager.approveReport(report, dean, comment);

        ApprovalDecision decision = new ApprovalDecision(reportId, dean.getDeanID(), true, comment);  //Create new AprrovalDesion object
        // dean.getDeanID()= dean's ID   ,    true=report is approved    ,   comment = dean's comment
        workflowManager.approveReport(report, dean, comment);     // The workflowManager is provided with the report, dean, comment
        decisions.add(decision);                                  //dean's desicion is saved in the decisions ArrayList
        publisher.publishApproved(reportId);                      //after the report is approved a notification is sent to the publisher
    }

    public void reject(String reportId, String comment)
            throws CommentRequiredException {
        if (comment == null || comment.isBlank()) {                   //check whether the rejection comment is empty or null
             System.out.println("A written comment is required to reject the report."); 
        }

        FeedbackReport report = getPendingReport(reportId);          //get the report and check whether it is pending
        workflowManager.rejectReport(report, dean, comment);         //change the report status to rejected

        ApprovalDecision decision = new ApprovalDecision(reportId, dean.getDeanID(), false, comment);
        decisions.add(decision);                                     
    }

    public List<ApprovalDecision> getDecisions() {                 //get all decision made by the dean
        return new ArrayList<>(decisions);                      
    }

    private FeedbackReport getPendingReport(String reportId) {     //find a report an check whether it is pending
        FeedbackReport report = workflowManager.findById(reportId);    
        if (report == null) {
             System.out.println("Report not found: " + reportId);
        }
        if (report.getStatus() != ReportStatus.PENDING_APPROVAL) {   // check whether the report is waiting for approval
             System.out.println("Report " + reportId + " is not pending approval.");
        }
        return report;
    }
}

