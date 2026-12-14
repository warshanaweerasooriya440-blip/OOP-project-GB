package com.feedback.analysis;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class BaseAnalysis<T> implements AnalysisStrategy<T> {

    // Counts how many times each answer appears
    public Map<T, Integer> count(List<T> answers) {
        Map<T, Integer> counts = new HashMap<>();
        for (T answer : answers) {
            // get current tally (0 if new answer) and add 1
            counts.put(answer, counts.getOrDefault(answer, 0) + 1);
        }
        return counts;
    }

    // Turns each count into a percentage of all answers
    public Map<T, Double> percentage(List<T> answers) {
        Map<T, Integer> counts = count(answers);
        Map<T, Double> percentages = new HashMap<>();
        int total = answers.size();
        for (Map.Entry<T, Integer> entry : counts.entrySet()) {
            double pct = (entry.getValue() * 100.0) / total;
            percentages.put(entry.getKey(), pct);
        }
        return percentages;
    }

    // Returns the most common answer
    public T mode(List<T> answers) throws noResponseException {
        if (answers == null || answers.isEmpty()) {
            throw new noResponseException("No responses to find the mode");
        }
        Map<T, Integer> counts = count(answers);
        T best = null;
        int bestCount = 0;
        for (Map.Entry<T, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > bestCount) {
                bestCount = entry.getValue();
                best = entry.getKey();
            }
        }
        return best;
    }
}