package com.mycompany.feedbacksystemg19simple;

// Simple console implementation of AlertService
public class ConsoleAlertService implements AlertService {

    @Override
    public void raiseAlert(AlertType type, String message) {
        // Print alert type and message to console
        System.out.println("[ALERT - " + type + "] " + message);
    }
}
