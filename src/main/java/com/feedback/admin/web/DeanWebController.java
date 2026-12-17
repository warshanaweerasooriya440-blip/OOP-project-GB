package com.feedback.admin.web;

import feedback.dean.ApprovalEventPublisher;
import feedback.dean.CommentRequiredException;
import feedback.dean.DeanReviewController;
import feedback.shared.Dean;
import feedback.shared.FeedbackReport;
import feedback.shared.ReportWorkflowManager;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Lists pending reports with checkboxes and lets the Dean approve or reject with a comment.
 */
@Controller
public class DeanWebController {

    private final ReportWorkflowManager workflowManager;
    private final DeanReviewController reviewController;
    private String lastNotification = null;

    public DeanWebController() {
        Dean dean = new Dean("D01", "Dr. Perera (Dean)", true);
        this.workflowManager = new ReportWorkflowManager();
        this.workflowManager.addReport(new FeedbackReport(
                "RPT-EC1022", "EC1022 - Electrical Systems (2026 S2)", "Prof. Chulantha Kulasekere"));
        this.workflowManager.addReport(new FeedbackReport(
                "RPT-EC2493", "EC2493 - Object Oriented Programming (2026 S2)", "Prof. Chulantha"));
        this.workflowManager.addReport(new FeedbackReport(
                "RPT-EC2132", "EC2132 - Microcomputers (2026 S2)", "Mr. Lasantha"));

        ApprovalEventPublisher publisher = reportId ->
                lastNotification = "Email notification triggered for approved report: " + reportId;
        this.reviewController = new DeanReviewController(dean, workflowManager, publisher);
    }

    @GetMapping("/dean")
    public String showDeanPortal(Model model) {
        model.addAttribute("pendingReports", reviewController.listPendingReports());
        model.addAttribute("allReports", workflowManager.getAllReports());
        model.addAttribute("decisions", reviewController.getDecisions());
        model.addAttribute("notification", lastNotification);
        return "dean";
    }

    @PostMapping("/dean/decision")
    public String submitDecision(@RequestParam(name = "reportIds", required = false) List<String> reportIds,
                                 @RequestParam(name = "action") String action,
                                 @RequestParam(name = "comment", defaultValue = "") String comment,
                                 Model model) {
        if (reportIds == null || reportIds.isEmpty()) {
            model.addAttribute("error", "Please select at least one report checkbox.");
            return showDeanPortal(model);
        }

        if (!"APPROVE".equalsIgnoreCase(action) && (comment == null || comment.isBlank())) {
            model.addAttribute("error", "A written comment is required to reject a report.");
            return showDeanPortal(model);
        }

        try {
            for (String reportId : reportIds) {
                if ("APPROVE".equalsIgnoreCase(action)) {
                    reviewController.approve(reportId, comment.isBlank() ? "Approved by Dean." : comment);
                } else {
                    reviewController.reject(reportId, comment);
                }
            }
            model.addAttribute("message", "Updated " + reportIds.size() + " report(s) (" + action + ").");
        } catch (CommentRequiredException | IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        }

        return showDeanPortal(model);
    }
}
