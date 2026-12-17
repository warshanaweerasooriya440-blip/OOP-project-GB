package com.mycompany.feedbacksystem;

import com.feedback.analysis.AnalysisEngine;
import com.feedback.analysis.CategoryQuestionResult;
import com.feedback.analysis.QuestionResult;
import com.feedback.analysis.RatingQuestionResult;
import com.feedback.analysis.SectionResults;
import com.feedback.analysis.SessionResults;
import com.feedback.analysis.noResponseException;
import com.feedback.analysis.sampleGenerator;
import com.feedback.report.domain.SectionResult;
import com.feedback.report.generator.TextReportGenerator;
import com.feedback.report.service.ReportService;
import com.feedback.report.storage.FileReportStorage;
import com.feedback.report.util.HighlightCalculator;
import com.feedback.report.util.ReportFileNamer;
import com.mycompany.feedbacksystemg19simple.AlertService;
import com.mycompany.feedbacksystemg19simple.CommentAnalysisEngine;
import com.mycompany.feedbacksystemg19simple.CommentSummary;
import com.mycompany.feedbacksystemg19simple.ConsoleAlertService;
import com.mycompany.feedbacksystemg19simple.ThresholdNotMetException;
import com.mycompany.feedbacksystemg19simple.WordListCommentAnalyzer;
import demo.Admin;
import demo.Dean;
import group56.AuditLogService;
import group56.FeedbackReport;
import group56.ReportWorkflowManager;
import group56.SecurityService;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * End-to-end runner connecting G9 (Analysis Engine), G19 (Threshold & Comments),
 * G45 (Report Generator), and G56 (Security, Approval Workflow & Audit Log).
 */
public class FeedbackSystem {

    public static void main(String[] args) {
        String sessionId = "EC1022-2026S2";
        String moduleCode = "EC1022";
        String moduleName = "Electrical Systems";
        String lecturerName = "Prof. Chulantha Kulasekere";
        String licSurname = "Kulasekere";
        int enrolledStudents = 50;

        System.out.println("===================================================");
        System.out.println("   ANONYMOUS STUDENT FEEDBACK SYSTEM (END-TO-END)  ");
        System.out.println("===================================================\n");

        try {
            // 1. Load sample anonymous responses (G9 sampleGenerator)
            List<Integer> q1Ratings = sampleGenerator.Q1Ratings(); // 40 responses
            List<Object> gradeChoices = List.of("A", "A", "B", "A", "C", "A", "B", "A");
            List<String> studentComments = List.of(
                    "Lectures are clear and very helpful.",
                    "Good pace overall with great practical examples.",
                    "Would appreciate more tutorial questions.",
                    "Slides are well organized and easy to follow.",
                    "Very interesting module."
            );
            int totalResponses = q1Ratings.size();

            // 2. G19: Enforce minimum anonymity threshold (5) & analyze comments
            System.out.println("[Step 1] G19: Checking response threshold & analyzing comments...");
            AlertService alertService = new ConsoleAlertService();
            CommentAnalysisEngine commentEngine = new CommentAnalysisEngine(
                    5, new WordListCommentAnalyzer(), alertService);
            CommentSummary commentSummary = commentEngine.processSessionComments(
                    totalResponses, sessionId, studentComments);
            System.out.println("  Threshold passed (" + totalResponses + " >= " + commentEngine.getMinimumThreshold() + ")");
            System.out.println("  Valid comments: " + commentSummary.getTotalComments()
                    + " | Positive: " + commentSummary.getPositiveCount()
                    + " | Neutral: " + commentSummary.getNeutralCount()
                    + " | Negative: " + commentSummary.getNegativeCount());

            // 3. G9: Run Analysis Engine on ratings, MCQ, sections, and session
            System.out.println("\n[Step 2] G9: Running Analysis Engine...");
            AnalysisEngine analysisEngine = new AnalysisEngine();

            RatingQuestionResult q1Result = (RatingQuestionResult) analysisEngine.analyzeQuestion(
                    "Q1: Explanations given by the lecturer", "RATING", q1Ratings);
            CategoryQuestionResult gradeResult = (CategoryQuestionResult) analysisEngine.analyzeQuestion(
                    "Expected Grade", "MCQ", gradeChoices);

            List<QuestionResult> lecturerQuestions = List.of(q1Result, gradeResult);
            double lecturerAvg = analysisEngine.calculateSectionAverage(lecturerQuestions);
            SectionResults lecturerSection = new SectionResults(
                    "Lecturer Evaluation", lecturerAvg, lecturerQuestions);

            SessionResults sessionResults = analysisEngine.analyzeSession(
                    sessionId, enrolledStudents, totalResponses, List.of(lecturerSection));

            System.out.printf("  Session ID      : %s%n", sessionResults.getSessionId());
            System.out.printf("  Response Rate   : %.2f%% (%d / %d)%n",
                    sessionResults.getResponseRate(), totalResponses, enrolledStudents);
            System.out.printf("  Overall Score   : %.2f / 5.0%n", sessionResults.getOverallScore());
            System.out.printf("  Q1 Mean/Med/Mode: %.2f / %.2f / %d (StdDev: %.2f)%n",
                    q1Result.getMean(), q1Result.getMedian(),
                    q1Result.getMode(), q1Result.getstandardDeviation());
            System.out.println("  Q1 Distribution : " + q1Result.getDistribution());
            System.out.println("  Grade Mode      : " + gradeResult.getModeOption()
                    + " | " + gradeResult.getPercentages());

            // 4. G45: Convert G9 results into G45 ReportData format & save report file
            System.out.println("\n[Step 3] G45: Generating & saving report...");
            List<SectionResult> reportSections = new ArrayList<>();
            for (SectionResults sec : sessionResults.getSections()) {
                Map<String, Double> questionMeans = new LinkedHashMap<>();
                for (QuestionResult qr : sec.getQuestionResults()) {
                    if (qr instanceof RatingQuestionResult r) {
                        questionMeans.put(r.getQuestionID(), r.getMean());
                    }
                }
                reportSections.add(new SectionResult(
                        sec.getSectionName(), sec.getSectionAverageScore(), questionMeans));
            }

            ReportService reportService = new ReportService(
                    new TextReportGenerator(),
                    new FileReportStorage(Path.of("reports")),
                    new ReportFileNamer(),
                    new HighlightCalculator());
            String savedPath = reportService.generateReport(
                    moduleCode, moduleName, lecturerName, licSurname,
                    2026, 2,
                    sessionResults.getResponseRate(),
                    sessionResults.getOverallScore(),
                    reportSections,
                    commentSummary.getAnonymizedComments());
            System.out.println("  Report saved to : " + savedPath);

            // 5. G56: Security authentication, workflow approval, and audit log
            System.out.println("\n[Step 4] G56: Running security & Dean approval workflow...");
            String adminSalt = SecurityService.generateSalt();
            String deanSalt = SecurityService.generateSalt();
            Admin admin = new Admin("A01", "admin@sliit.lk",
                    SecurityService.hashPassword("AdminPass123!", adminSalt), adminSalt);
            Dean dean = new Dean("D01", "dean@sliit.lk",
                    SecurityService.hashPassword("DeanPass123!", deanSalt), deanSalt);

            SecurityService security = new SecurityService(List.of(admin, dean));
            AuditLogService auditLog = new AuditLogService();
            ReportWorkflowManager workflow = new ReportWorkflowManager(security, auditLog);

            Admin loggedAdmin = (Admin) security.authenticate(admin.getEmail(), "AdminPass123!");
            Dean loggedDean = (Dean) security.authenticate(dean.getEmail(), "DeanPass123!");

            FeedbackReport report = new FeedbackReport("RPT-" + sessionId, moduleCode);
            workflow.submitForApproval(report, loggedAdmin);
            workflow.approveReport(report, loggedDean, "Approved.");

            System.out.println("  Final Status    : " + report.getStatus());
            System.out.println("  Audit Log       :");
            for (String entry : auditLog.getLogsForReport(report.getReportId())) {
                System.out.println("    - " + entry);
            }

            System.out.println("\n===================================================");
            System.out.println("          END-TO-END WORKFLOW COMPLETED            ");
            System.out.println("===================================================");

        } catch (noResponseException | ThresholdNotMetException e) {
            System.err.println("Analysis stopped: " + e.getMessage());
        }
    }
}
