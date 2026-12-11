package com.feedback.report.domain;

import com.feedback.report.exception.ReportGenerationException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Everything the report needs, in one bundle. It only holds data and cannot be changed. */
public final class ReportData {

    private final String moduleCode;
    private final String moduleName;
    private final String lecturerName;
    private final String semester;
    private final double responseRate;      // percent, 0 to 100
    private final double overallScore;      // 1 to 5
    private final List<SectionResult> sections;
    private final List<String> strengths;
    private final List<String> improvements;
    // Anonymous comments. Replace with G19's CommentSummary when G19 shares it.
    private final List<String> comments;
    private final String approvedBy;        // null until the Dean approves
    private final LocalDate approvedDate;   // null until the Dean approves

    public ReportData(String moduleCode, String moduleName, String lecturerName,
                      String semester, double responseRate, double overallScore,
                      List<SectionResult> sections, List<String> strengths,
                      List<String> improvements, List<String> comments,
                      String approvedBy, LocalDate approvedDate) {
        this.moduleCode = requireText(moduleCode, "Module code");
        this.moduleName = requireText(moduleName, "Module name");
        this.lecturerName = requireText(lecturerName, "Lecturer name");
        this.semester = requireText(semester, "Semester");
        if (responseRate < 0 || responseRate > 100) {
            throw new ReportGenerationException("Response rate must be between 0 and 100");
        }
        if (overallScore < 1 || overallScore > 5) {
            throw new ReportGenerationException("Overall score must be between 1 and 5");
        }
        if (sections == null || sections.isEmpty()) {
            throw new ReportGenerationException("At least one section is required");
        }
        this.responseRate = responseRate;
        this.overallScore = overallScore;
        this.sections = List.copyOf(sections);
        this.strengths = strengths == null ? List.of() : List.copyOf(strengths);
        this.improvements = improvements == null ? List.of() : List.copyOf(improvements);
        this.comments = comments == null ? List.of() : List.copyOf(comments);
        this.approvedBy = approvedBy;
        this.approvedDate = approvedDate;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new ReportGenerationException(label + " is required");
        }
        return value.trim();
    }

    public String getModuleCode() { return moduleCode; }
    public String getModuleName() { return moduleName; }
    public String getLecturerName() { return lecturerName; }
    public String getSemester() { return semester; }
    public double getResponseRate() { return responseRate; }
    public double getOverallScore() { return overallScore; }
    public List<SectionResult> getSections() { return sections; }
    public List<String> getStrengths() { return strengths; }
    public List<String> getImprovements() { return improvements; }
    public List<String> getComments() { return comments; }
    public String getApprovedBy() { return approvedBy; }
    public LocalDate getApprovedDate() { return approvedDate; }

    public static void main(String[] args) {
        SectionResult lecturer = new SectionResult("Lecturer", 4.2,
                Map.of("Explanations given by the lecturer", 4.5,
                       "Responds to students' questions", 3.9));
        ReportData data = new ReportData("EC2493", "Object Oriented Programming",
                "Perera", "2026 Semester 2", 82.5, 4.2, List.of(lecturer),
                List.of("Explanations"), List.of("Workload"),
                List.of("Great module"), null, null);
        System.out.println(data.getModuleCode() + " | score " + data.getOverallScore()
                + " | sections " + data.getSections().size());
    }
}