package com.feedback.report.exception;

/** Thrown when a report cannot be built or named. */
public class ReportGenerationException extends RuntimeException {

    public ReportGenerationException(String message) {
        super(message);
    }
}
