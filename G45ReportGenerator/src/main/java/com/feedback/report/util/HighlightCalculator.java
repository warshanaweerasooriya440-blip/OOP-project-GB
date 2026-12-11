package com.feedback.report.util;

import com.feedback.report.domain.SectionResult;
import com.feedback.report.exception.ReportGenerationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Works out the top strengths and the top areas for improvement from the scores. */
public final class HighlightCalculator {

    /** The n questions with the HIGHEST average scores. */
    public List<String> topStrengths(List<SectionResult> sections, int n) {
        return pick(sections, n, true);
    }

    /** The n questions with the LOWEST average scores. */
    public List<String> topImprovements(List<SectionResult> sections, int n) {
        return pick(sections, n, false);
    }

    /** Picks n questions, either the highest scores (highest = true) or the lowest. */
    private List<String> pick(List<SectionResult> sections, int n, boolean highest) {
        if (sections == null || sections.isEmpty()) {
            throw new ReportGenerationException("Sections are required to find highlights");
        }
        if (n < 1) {
            throw new ReportGenerationException("n must be at least 1");
        }

        // Step 1: put every question and its score into two matching lists.
        List<String> names = new ArrayList<>();
        List<Double> scores = new ArrayList<>();
        for (SectionResult section : sections) {
            for (Map.Entry<String, Double> entry : section.getQuestionAverages().entrySet()) {
                names.add(entry.getKey());
                scores.add(entry.getValue());
            }
        }

        // Step 2: n times, find the best remaining question, save it, then remove it.
        List<String> result = new ArrayList<>();
        int count = Math.min(n, names.size());
        for (int i = 0; i < count; i++) {
            int best = 0;
            for (int j = 1; j < names.size(); j++) {
                boolean better = highest
                        ? scores.get(j) > scores.get(best)
                        : scores.get(j) < scores.get(best);
                if (better) {
                    best = j;
                }
            }
            result.add(names.get(best)
                    + " (" + String.format(Locale.US, "%.1f", scores.get(best)) + ")");
            names.remove(best);
            scores.remove(best);
        }
        return result;
    }

    public static void main(String[] args) {
        SectionResult lecturer = new SectionResult("Lecturer", 4.4, Map.of(
                "Explanations given by the lecturer", 4.5,
                "Responds to students' questions", 3.9,
                "Comes to class on time", 4.8));
        SectionResult module = new SectionResult("Module", 3.4, Map.of(
                "Course materials are well prepared", 4.1,
                "Resources available when needed", 2.8,
                "Workload of the subject", 3.2));

        HighlightCalculator calc = new HighlightCalculator();
        List<SectionResult> sections = List.of(lecturer, module);
        System.out.println("Strengths: " + calc.topStrengths(sections, 2));
        System.out.println("Improvements: " + calc.topImprovements(sections, 2));
    }
}