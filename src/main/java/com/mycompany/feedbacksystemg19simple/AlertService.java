package com.mycompany.feedbacksystemg19simple;
// Handless sending  alert messages
public interface AlertService {
    void raiseAlert(AlertType type, String message);
}
