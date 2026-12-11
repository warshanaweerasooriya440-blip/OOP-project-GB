package com.feedback.report.domain;

import com.feedback.report.exception.ReportGenerationException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The result for one section of the feedback form, for example Lecturer or Module. */
public final class SectionResult {

    private final String sectionName;
    private final double averageScore;
    // Question text -> average score. Replace with G9's QuestionStats when G9 shares it.
    private final Map<String, Double> questionAverages;

    public SectionResult(String sectionName, double averageScore,
                         Map<String, Double> questionAverages) {
        if (sectionName == null || sectionName.isBlank()) {
            throw new ReportGenerationException("Section name is required");
        }
        if (averageScore < 1 || averageScore > 5) {
            throw new ReportGenerationException("Average score must be between 1 and 5");
        }
        if (questionAverages == null || questionAverages.isEmpty()) {
            throw new ReportGenerationException("A section needs at least one question");
        }
        this.sectionName = sectionName.trim();
        this.averageScore = averageScore;
        this.questionAverages = new LinkedHashMap<>(questionAverages);
    }

    public String getSectionName() { return sectionName; }

    public double getAverageScore() { return averageScore; }

    public Map<String, Double> getQuestionAverages() {
        return Collections.unmodifiableMap(questionAverages);
    }
}