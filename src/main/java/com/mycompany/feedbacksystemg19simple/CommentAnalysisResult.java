package com.mycompany.feedbacksystemg19simple;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Stores the detailed output from comment analysis
public class CommentAnalysisResult {
    private int totalComments;
    private Map<Sentiment, Integer> sentimentCounts;
    private Map<String, Integer> keywordFrequency;
    private List<TaggedComment> anonymousComments;

    // Constructor to initialize analysis results
    public CommentAnalysisResult(
            int totalComments,
            Map<Sentiment, Integer> sentimentCounts,
            Map<String, Integer> keywordFrequency,
            List<TaggedComment> anonymousComments
    ) {
        this.totalComments = totalComments;

        // Avoid null maps and list, and keep them read-only
        if (sentimentCounts == null) {
            this.sentimentCounts = new HashMap<>();
        } else {
            this.sentimentCounts = Collections.unmodifiableMap(new HashMap<>(sentimentCounts));
        }

        if (keywordFrequency == null) {
            this.keywordFrequency = new LinkedHashMap<>();
        } else {
            this.keywordFrequency = Collections.unmodifiableMap(new LinkedHashMap<>(keywordFrequency));
        }

        if (anonymousComments == null) {
            this.anonymousComments = new ArrayList<>();
        } else {
            this.anonymousComments = Collections.unmodifiableList(new ArrayList<>(anonymousComments));
        }
    }

    public int getTotalComments() {
        return totalComments;
    }

    public Map<Sentiment, Integer> getSentimentCounts() {
        return sentimentCounts;
    }

    public Map<String, Integer> getKeywordFrequency() {
        return keywordFrequency;
    }

    public List<TaggedComment> getAnonymousComments() {
        return anonymousComments;
    }

    // Simple class to hold one anonymous comment with its sentiment tag
    public static class TaggedComment {
        private String commentText;
        private Sentiment sentiment;

        public TaggedComment(String commentText, Sentiment sentiment) {
            this.commentText = commentText;
            this.sentiment = sentiment;
        }

        public String getCommentText() {
            return commentText;
        }

        public Sentiment getSentiment() {
            return sentiment;
        }
    }
}
