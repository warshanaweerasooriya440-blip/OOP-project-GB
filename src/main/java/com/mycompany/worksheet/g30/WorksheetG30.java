package com.mycompany.worksheet.g30;

import feedback.dean.ApprovalEventPublisher;
import feedback.dean.ApprovalDecision;
import feedback.dean.CommentRequiredException;
import feedback.dean.DeanReviewController;
import feedback.shared.Dean;
import feedback.shared.FeedbackReport;
import feedback.shared.ReportStatus;
import feedback.shared.ReportWorkflowManager;

public class WorksheetG30 {

    public static void main(String[] args) {
        // 1. Create the dean and workflow manager.
        Dean dean = new Dean("D001", "Dr. Perera", true);
        ReportWorkflowManager workflowManager = new ReportWorkflowManager();

        // 2. Add sample feedback reports to the workflow.
        workflowManager.addReport(new FeedbackReport(
                "RPT001", "Feedback about Database Systems", "Student A"));
        workflowManager.addReport(new FeedbackReport(
                "RPT002", "Feedback about Software Engineering", "Student B"));
        workflowManager.addReport(new FeedbackReport(
                "RPT003", "Feedback about Computer Networks", "Student C"));

        // 3. Create a simple publisher to demonstrate the approval notification.
        ApprovalEventPublisher publisher = reportId ->
                System.out.println("[EMAIL EVENT] Approval notification published for " + reportId);

        // 4. Create the dean review controller.
        DeanReviewController controller =
                new DeanReviewController(dean, workflowManager, publisher);

        System.out.println("DEAN FEEDBACK REVIEW DEMO");
        System.out.println("Logged in as: " + dean.getName()
                + " (" + dean.getDeanID() + ")");

        // 5. Display reports waiting for the dean's approval.
        System.out.println("\n--- Pending reports ---");
        for (FeedbackReport report : controller.listPendingReports()) {
            System.out.println(report);
        }

        // 6. Approve one report.
        System.out.println("\n--- Approving RPT001 ---");
        controller.approve("RPT001", "Reviewed and approved.");

        // 7. Reject another report. A rejection comment is compulsory.
        System.out.println("\n--- Rejecting RPT002 ---");
        try {
            controller.reject("RPT002",
                    "Please provide more detailed evidence in the report.");
        } catch (CommentRequiredException e) {
            System.out.println("Rejection failed: " + e.getMessage());
        }

        // 8. Show the final report statuses.
        System.out.println("\n--- Final report statuses ---");
        for (FeedbackReport report : workflowManager.getAllReports()) {
            System.out.println(report.getReportId() + " | "
                    + report.getTitle() + " | " + report.getStatus());
        }

        // 9. Display the decisions made by the dean.
        System.out.println("\n--- Dean decisions ---");
        for (ApprovalDecision decision : controller.getDecisions()) {
            System.out.println(decision);
        }

        // 10. Show the remaining pending report.
        System.out.println("\n--- Reports still pending ---");
        for (FeedbackReport report : controller.listPendingReports()) {
            System.out.println(report);
        }

        System.out.println("\nDEMO COMPLETED");
    }
}
