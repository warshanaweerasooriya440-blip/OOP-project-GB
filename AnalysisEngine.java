package com.mycompany.mavenproject2;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnalysisEngine {

    // Chooses the right analyser for the question type
    public AnalysisStrategy<T> pickStrategy(String questionType) {
        switch (questionType.toUpperCase()) {
            case "RATING":
                return new RatingAnalysis();
            case "MCQ":
            case "YES/NO":
                return new CategoryAnalysis();
            default:
                throw new IllegalArgumentException("Unknown question type: " + questionType);
        }
    }
    // Average of the means of the rating questions in a section
    public double calculateSectionAverage(List<QuestionResult> results) {
        double sum = 0;
        int count = 0;
        for (QuestionResult r : results) {
            // only rating results have a mean
            if (r instanceof RatingQuestionResult) {
                sum += ((RatingQuestionResult) r).getMean();
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    // Average of all section averages
    public double calculateOverallScore(List<SectionResults> sections) {
        if (sections.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (SectionResults s : sections) {
            sum += s.getSectionAverageScore();
        }
        return sum / sections.size();
    }
}