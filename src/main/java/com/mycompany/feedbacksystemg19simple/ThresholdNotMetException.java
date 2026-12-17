package com.mycompany.feedbacksystemg19simple;
// Custom exception when responses are below the required threshold
public class ThresholdNotMetException extends Exception {

    private int actualCount;
    private int requiredThreshold;
// Save the message and responses counts
    public ThresholdNotMetException(String message, int actualCount, int requiredThreshold) {
        super(message);
        // assing actual count and requird count
        this.actualCount = actualCount;
        this.requiredThreshold = requiredThreshold;
    }

    public int getActualCount() {
        return actualCount;
    }

    public int getRequiredThreshold() {
        return requiredThreshold;
    }
}
