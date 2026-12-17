package com.mycompany.feedbacksystemg19simple;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Integrated main class for Subgroup G19 (Threshold + Comment Analysis + Summary)
public class Main {
    public static void main(String[] args) {
        // Create alert service and word-list comment analyzer
        AlertService alertService = new ConsoleAlertService();
        CommentAnalyzer analyzer = new WordListCommentAnalyzer();

        // Create G19 analysis engine with minimum threshold = 5
        CommentAnalysisEngine engine = new CommentAnalysisEngine(5, analyzer, alertService);

        System.out.println("=== Test 1: Threshold Not Met (FR15) ===");
        try {
            engine.evaluateThreshold(3, "SESSION-101");
        } catch (ThresholdNotMetException e) {
            System.out.println("Exception caught: " + e.getMessage());
            System.out.println("Actual: " + e.getActualCount() + ", Required: " + e.getRequiredThreshold());
        }

        System.out.println("\n=== Test 2: Threshold Met & Integrated Comment Analysis (FR15 + FR13) ===");
        List<String> comments = new ArrayList<>();
        comments.add("Lectures are clear and very helpful, though labs felt a bit fast.");
        comments.add("Very confusing tutorial instructions and too rushed.");
        comments.add("   ");
        comments.add("Good pace overall.");
        comments.add("Slides are available on time.");
        comments.add("Lab sessions are slow and confusing");
        comments.add("Good examples and great pace");

        try {
            // Check threshold (6 responses >= 5) and analyze comments together
            CommentSummary summary = engine.processSessionComments(6, "SESSION-102", comments);
            System.out.println("Threshold passed: true");
            System.out.println("Total valid comments: " + summary.getTotalComments());
            System.out.println("Positive: " + summary.getPositiveCount()
                    + ", Neutral: " + summary.getNeutralCount()
                    + ", Negative: " + summary.getNegativeCount());
            System.out.println("Keywords (sorted): " + summary.getKeywordFrequencies());

            System.out.println("Anonymized comments:");
            List<String> anonComments = summary.getAnonymizedComments();
            for (int i = 0; i < anonComments.size(); i++) {
                System.out.println(" " + (i + 1) + ". " + anonComments.get(i));
            }

            // Export summary to text file
            engine.exportSummaryToTextFile(summary, "comment_summary_report.txt");
            System.out.println("\nSaved report to comment_summary_report.txt");
        } catch (ThresholdNotMetException e) {
            System.out.println("Threshold error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }

        System.out.println("\n=== Test 3: Edge Cases ===");
        try {
            boolean exactBoundary = engine.evaluateThreshold(5, "SESSION-103");
            System.out.println("Exact threshold (5 == 5) passed: " + exactBoundary);
        } catch (ThresholdNotMetException e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }

        CommentSummary emptySummary = engine.analyzeComments(new ArrayList<>());
        System.out.println("Empty list total comments: " + emptySummary.getTotalComments());

        CommentSummary nullSummary = engine.analyzeComments(null);
        System.out.println("Null list total comments: " + nullSummary.getTotalComments());
    }
}
