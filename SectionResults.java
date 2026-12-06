package com.mycompany.mavenproject2;

import java.util.List;

public class SectionResults {
    private String sectionName;
    private double sectionAverageScore;
    private List<QuestionResult> questionResults;

    public SectionResults(String sectionName, double sectionAverageScore,
                          List<QuestionResult> questionResults) {
        this.sectionName = sectionName;
        this.sectionAverageScore = sectionAverageScore;
        this.questionResults = questionResults;
    }

    public String getSectionName() {
        return sectionName;
    }

    public double getSectionAverageScore() {
        return sectionAverageScore;
    }

    public List<QuestionResult> getQuestionResults() {
        return questionResults;
    }
}
