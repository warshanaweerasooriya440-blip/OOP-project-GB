package com.mycompany.feedbacksystemg19simple;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
//Stores the final comment analysis summery  data
public class CommentSummary {
    private int totalComments;
    private int positiveCount;
    private int neutralCount;
    private int negativeCount;
    private Map<String, Integer> keywordFrequencies;
    private List<String> anonymizedComments;
// Constructor to initialize summery values
    public CommentSummary(
            int totalComments,
            int positiveCount,
            int neutralCount,
            int negativeCount,
            Map<String, Integer> keywordFrequencies,
            List<String> anonymizedComments
    ) {
        this.totalComments = totalComments;
        this.positiveCount = positiveCount;
        this.neutralCount = neutralCount;
        this.negativeCount = negativeCount;
// Avoid null map and keep it read-only
        if (keywordFrequencies == null) {
            this.keywordFrequencies = new LinkedHashMap<>();
        } else {
            this.keywordFrequencies = Collections.unmodifiableMap(new LinkedHashMap<>(keywordFrequencies));
        }
// Avoid null list and keep it read it read only
        if (anonymizedComments == null) {
            this.anonymizedComments = new ArrayList<>();
        } else {
            this.anonymizedComments = Collections.unmodifiableList(new ArrayList<>(anonymizedComments));
        }
    }
// Getters for summery fields 
    public int getTotalComments() {
        return totalComments;
    }

    public int getPositiveCount() {
        return positiveCount;
    }

    public int getNeutralCount() {
        return neutralCount;
    }

    public int getNegativeCount() {
        return negativeCount;
    }

    public Map<String, Integer> getKeywordFrequencies() {
        return keywordFrequencies;
    }

    public List<String> getAnonymizedComments() {
        return anonymizedComments;
    }
}
