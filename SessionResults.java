package com.mycompany.mavenproject2;

import java.util.List;

public class SessionResults {
    private String sessionId;
    private double responseRate;
    private double overallScore;
    private List<SectionResults> sections;

    public SessionResults(String sessionId, double responseRate,
                          double overallScore, List<SectionResults> sections) {
        this.sessionId = sessionId;
        this.responseRate = responseRate;
        this.overallScore = overallScore;
        this.sections = sections;
    }

    public String getSessionId() {
        return sessionId;
    }

    public double getResponseRate() {
        return responseRate;
    }

    public double getOverallScore() {
        return overallScore;
    }

    public List<SectionResults> getSections() {
        return sections;
    }
}