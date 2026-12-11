package com.feedback.report.generator;

import com.feedback.report.domain.ReportData;
import com.feedback.report.domain.SectionResult;
import com.feedback.report.exception.ReportGenerationException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.Map;

/** Generates the student feedback report as plain text (TXT), not PDF. */
public final class TextReportGenerator implements ReportGenerator {

    private static final DecimalFormat NUMBER = new DecimalFormat("0.00");

    @Override
    public byte[] generate(ReportData data) {
        if (data == null) {
            throw new ReportGenerationException("Report data cannot be null");
        }

        StringBuilder report = new StringBuilder();
        appendHeading(report, "STUDENT FEEDBACK REPORT");
        report.append("Module Name       : ").append(data.getModuleName()).append('\n');
        report.append("Module Code       : ").append(data.getModuleCode()).append('\n');
        report.append("Lecturer          : ").append(data.getLecturerName()).append('\n');
        report.append("Semester          : ").append(data.getSemester()).append('\n');
        report.append("Response Rate     : ").append(NUMBER.format(data.getResponseRate())).append("%\n");
        report.append("Overall Score     : ").append(NUMBER.format(data.getOverallScore())).append(" / 5\n\n");

        appendHeading(report, "1. REPORT SUMMARY");
        report.append("This report presents the student feedback for ")
              .append(data.getModuleName()).append(" (")
              .append(data.getModuleCode()).append(").\n");
        report.append("Number of sections: ").append(data.getSections().size()).append("\n\n");

        appendHeading(report, "2. SECTION RESULTS");
        for (SectionResult section : data.getSections()) {
            report.append("Section: ").append(section.getSectionName()).append('\n');
            report.append("Average Score: ").append(NUMBER.format(section.getAverageScore()))
                  .append(" / 5\n");
            if (!section.getQuestionAverages().isEmpty()) {
                report.append("Question Details:\n");
                for (Map.Entry<String, Double> question : section.getQuestionAverages().entrySet()) {
                    report.append("  - ").append(question.getKey()).append(" : ")
                          .append(NUMBER.format(question.getValue())).append(" / 5\n");
                }
            }
            report.append('\n');
        }

        appendHeading(report, "3. KEY STRENGTHS");
        appendItems(report, data.getStrengths());
        report.append('\n');

        appendHeading(report, "4. AREAS FOR IMPROVEMENT");
        appendItems(report, data.getImprovements());
        report.append('\n');

        appendHeading(report, "5. ANONYMOUS STUDENT COMMENTS");
        if (data.getComments().isEmpty()) {
            report.append("No comments were provided.\n");
        } else {
            for (int i = 0; i < data.getComments().size(); i++) {
                report.append(i + 1).append(". ").append(data.getComments().get(i)).append('\n');
            }
        }

        if (data.getApprovedBy() != null && !data.getApprovedBy().isBlank()) {
            report.append("\nApproved By: ").append(data.getApprovedBy()).append('\n');
            if (data.getApprovedDate() != null) {
                report.append("Approval Date: ").append(data.getApprovedDate()).append('\n');
            }
        }

        report.append("\nGenerated automatically by the Student Feedback System.\n");
        return report.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void appendHeading(StringBuilder report, String heading) {
        report.append(heading).append('\n');
        report.append("=".repeat(heading.length())).append('\n');
    }

    private static void appendItems(StringBuilder report, java.util.List<String> items) {
        if (items.isEmpty()) {
            report.append("Not available.\n");
            return;
        }
        for (String item : items) {
            report.append("- ").append(item).append('\n');
        }
    }
}
