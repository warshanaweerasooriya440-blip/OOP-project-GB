package com.mycompany.feedbacksystemg19simple;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Analyzes comments using positive, negative, and stop word lists
public class WordListCommentAnalyzer implements CommentAnalyzer {

    // Simple built-in word lists (can be expanded by the group)
    private List<String> positiveWords;
    private List<String> negativeWords;
    private List<String> stopWords;

    public WordListCommentAnalyzer() {
        this.positiveWords = new ArrayList<>();
        positiveWords.add("good");
        positiveWords.add("great");
        positiveWords.add("clear");
        positiveWords.add("helpful");
        positiveWords.add("organized");
        positiveWords.add("fair");
        positiveWords.add("engaging");
        positiveWords.add("excellent");

        this.negativeWords = new ArrayList<>();
        negativeWords.add("bad");
        negativeWords.add("poor");
        negativeWords.add("unclear");
        negativeWords.add("confusing");
        negativeWords.add("fast");
        negativeWords.add("slow");
        negativeWords.add("hard");
        negativeWords.add("difficult");
        negativeWords.add("rushed");

        // Common filler words ignored when counting top keywords
        this.stopWords = new ArrayList<>();
        stopWords.add("the");
        stopWords.add("is");
        stopWords.add("are");
        stopWords.add("was");
        stopWords.add("were");
        stopWords.add("a");
        stopWords.add("an");
        stopWords.add("and");
        stopWords.add("or");
        stopWords.add("to");
        stopWords.add("of");
        stopWords.add("in");
        stopWords.add("for");
        stopWords.add("it");
        stopWords.add("very");
    }

    @Override
    public CommentAnalysisResult analyze(List<String> rawComments) {
        Map<Sentiment, Integer> sentimentCounts = new HashMap<>();
        sentimentCounts.put(Sentiment.POSITIVE, 0);
        sentimentCounts.put(Sentiment.NEGATIVE, 0);
        sentimentCounts.put(Sentiment.NEUTRAL, 0);

        Map<String, Integer> frequencyMap = new HashMap<>();
        List<CommentAnalysisResult.TaggedComment> taggedList = new ArrayList<>();

        if (rawComments == null || rawComments.isEmpty()) {
            return new CommentAnalysisResult(0, sentimentCounts, new LinkedHashMap<>(), taggedList);
        }

        for (int i = 0; i < rawComments.size(); i++) {
            String raw = rawComments.get(i);
            if (raw == null || raw.trim().isEmpty()) {
                continue;
            }

            // Clean text without storing any user/student metadata
            String cleaned = raw.toLowerCase().replaceAll("[^a-z0-9 ]", " ").trim();
            String[] words;
            if (cleaned.isEmpty()) {
                words = new String[0];
            } else {
                words = cleaned.split(" ");
            }

            int posScore = 0;
            int negScore = 0;

            for (int j = 0; j < words.length; j++) {
                String word = words[j].trim();
                if (word.isEmpty()) {
                    continue;
                }

                if (positiveWords.contains(word)) {
                    posScore++;
                }
                if (negativeWords.contains(word)) {
                    negScore++;
                }
                if (!stopWords.contains(word) && word.length() > 1) {
                    if (frequencyMap.containsKey(word)) {
                        int oldCount = frequencyMap.get(word);
                        frequencyMap.put(word, oldCount + 1);
                    } else {
                        frequencyMap.put(word, 1);
                    }
                }
            }

            Sentiment tag = determineSentiment(posScore, negScore);
            int currentCount = sentimentCounts.get(tag);
            sentimentCounts.put(tag, currentCount + 1);

            taggedList.add(new CommentAnalysisResult.TaggedComment(raw.trim(), tag));
        }

        // Sort keyword frequency from highest count to lowest
        Map<String, Integer> sortedFrequency = sortByFrequencyDescending(frequencyMap);

        return new CommentAnalysisResult(
                taggedList.size(),
                sentimentCounts,
                sortedFrequency,
                taggedList
        );
    }

    // Decide sentiment by comparing positive and negative word counts
    private Sentiment determineSentiment(int posScore, int negScore) {
        if (posScore > negScore) {
            return Sentiment.POSITIVE;
        } else if (negScore > posScore) {
            return Sentiment.NEGATIVE;
        } else {
            return Sentiment.NEUTRAL;
        }
    }

    // Simple sorting method (highest count first) using basic loops
    private Map<String, Integer> sortByFrequencyDescending(Map<String, Integer> map) {
        List<String> keys = new ArrayList<>(map.keySet());

        // Compare counts and swap keys if a later count is bigger
        for (int i = 0; i < keys.size() - 1; i++) {
            for (int j = i + 1; j < keys.size(); j++) {
                int countI = map.get(keys.get(i));
                int countJ = map.get(keys.get(j));
                if (countJ > countI) {
                    String temp = keys.get(i);
                    keys.set(i, keys.get(j));
                    keys.set(j, temp);
                }
            }
        }

        Map<String, Integer> sortedMap = new LinkedHashMap<>();
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            sortedMap.put(key, map.get(key));
        }
        return sortedMap;
    }
}
