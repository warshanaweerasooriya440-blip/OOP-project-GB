package com.mycompany.feedbacksystemg19simple;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Main G19 engine that checks minimum threshold and builds comment summary
public class CommentAnalysisEngine {
    private int minimumThreshold;
    private CommentAnalyzer commentAnalyzer;
    private AlertService alertService;

    // Constructor with threshold, analyzer, and alert service
    public CommentAnalysisEngine(
            int minimumThreshold,
            CommentAnalyzer commentAnalyzer,
            AlertService alertService
    ) {
        if (minimumThreshold < 0) {
            this.minimumThreshold = 0;
        } else {
            this.minimumThreshold = minimumThreshold;
        }

        // Use WordListCommentAnalyzer by default if none is given
        if (commentAnalyzer == null) {
            this.commentAnalyzer = new WordListCommentAnalyzer();
        } else {
            this.commentAnalyzer = commentAnalyzer;
        }

        this.alertService = alertService;
    }

    // Getter for minimum response threshold
    public int getMinimumThreshold() {
        return minimumThreshold;
    }

    // Check if response count meets the minimum threshold (FR15)
    public boolean evaluateThreshold(int responseCount, String sessionId) throws ThresholdNotMetException {
        if (responseCount < minimumThreshold) {
            String safeSessionId = sessionId;
            if (safeSessionId == null || safeSessionId.trim().isEmpty()) {
                safeSessionId = "UNKNOWN";
            }

            String message = "Low responses for session " + safeSessionId
                    + ": actual=" + responseCount
                    + ", required=" + minimumThreshold;

            if (alertService != null) {
                alertService.raiseAlert(AlertType.LOW_RESPONSES, message);
            }

            throw new ThresholdNotMetException(message, responseCount, minimumThreshold);
        }
        return true;
    }

    // Run comment analysis using CommentAnalyzer and build CommentSummary
    public CommentSummary analyzeComments(List<String> comments) {
        CommentAnalysisResult result = commentAnalyzer.analyze(comments);

        int totalComments = result.getTotalComments();
        int positiveCount = getCountForSentiment(result.getSentimentCounts(), Sentiment.POSITIVE);
        int neutralCount = getCountForSentiment(result.getSentimentCounts(), Sentiment.NEUTRAL);
        int negativeCount = getCountForSentiment(result.getSentimentCounts(), Sentiment.NEGATIVE);

        Map<String, Integer> keywordFrequencies = result.getKeywordFrequency();

        // Convert tagged comments into simple anonymized comment strings
        List<String> anonymizedComments = new ArrayList<>();
        List<CommentAnalysisResult.TaggedComment> taggedList = result.getAnonymousComments();
        for (int i = 0; i < taggedList.size(); i++) {
            CommentAnalysisResult.TaggedComment item = taggedList.get(i);
            anonymizedComments.add("[" + item.getSentiment() + "] " + item.getCommentText());
        }

        return new CommentSummary(
                totalComments,
                positiveCount,
                neutralCount,
                negativeCount,
                keywordFrequencies,
                anonymizedComments
        );
    }

    // Full G19 workflow: check threshold first, then analyze comments
    public CommentSummary processSessionComments(
            int responseCount,
            String sessionId,
            List<String> comments
    ) throws ThresholdNotMetException {
        evaluateThreshold(responseCount, sessionId);
        return analyzeComments(comments);
    }

    // Export the final comment summary to a text file
    public void exportSummaryToTextFile(CommentSummary summary, String fileName) throws IOException {
        if (summary == null) {
            throw new IllegalArgumentException("CommentSummary cannot be null");
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name cannot be null or empty");
        }

        PrintWriter writer = new PrintWriter(new FileWriter(fileName));
        writer.println("=== COMMENT ANALYSIS SUMMARY ===");
        writer.println("Total Valid Comments: " + summary.getTotalComments());
        writer.println("Positive Comments: " + summary.getPositiveCount());
        writer.println("Neutral Comments: " + summary.getNeutralCount());
        writer.println("Negative Comments: " + summary.getNegativeCount());
        writer.println();

        writer.println("--- Keyword Frequencies ---");
        Map<String, Integer> keywords = summary.getKeywordFrequencies();
        if (keywords.isEmpty()) {
            writer.println("(No keywords found)");
        } else {
            for (Map.Entry<String, Integer> entry : keywords.entrySet()) {
                writer.println(entry.getKey() + ": " + entry.getValue());
            }
        }
        writer.println();

        writer.println("--- Anonymized Comments ---");
        List<String> anonComments = summary.getAnonymizedComments();
        if (anonComments.isEmpty()) {
            writer.println("(No comments available)");
        } else {
            for (int i = 0; i < anonComments.size(); i++) {
                writer.println((i + 1) + ". " + anonComments.get(i));
            }
        }

        writer.close();
    }

    // Helper method to safely read sentiment count from map
    private int getCountForSentiment(Map<Sentiment, Integer> counts, Sentiment sentiment) {
        if (counts == null || !counts.containsKey(sentiment)) {
            return 0;
        }
        Integer value = counts.get(sentiment);
        if (value == null) {
            return 0;
        }
        return value;
    }
}
