package com.feedback.report.generator;

import com.feedback.report.domain.ReportData;
import java.nio.charset.StandardCharsets;

/** A simple text report. This is a stand-in until Wojethma's real generator is ready. */
public final class SimpleTextReportGenerator implements ReportGenerator {

    @Override
    public byte[] generate(ReportData data) {
        StringBuilder text = new StringBuilder();
        text.append("REPORT: ").append(data.getModuleCode())
            .append(" ").append(data.getModuleName()).append("\n");
        text.append("Lecturer: ").append(data.getLecturerName()).append("\n");
        text.append("Semester: ").append(data.getSemester()).append("\n");
        text.append("Overall score: ").append(data.getOverallScore()).append("\n");
        text.append("Strengths: ").append(data.getStrengths()).append("\n");
        text.append("Improvements: ").append(data.getImprovements()).append("\n");
        return text.toString().getBytes(StandardCharsets.UTF_8);
    }
}