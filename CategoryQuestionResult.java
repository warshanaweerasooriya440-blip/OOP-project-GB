package com.mycompany.mavenproject2;

import java.util.Map;

public class CategoryQuestionResult extends QuestionResult {
    private Map<Object, Double> percentages;
    private Object modeOption;

    
    public CategoryQuestionResult(String questionId, int responseCount,
                                  Map<Object, Double> percentages, Object modeOption) {
        super(questionId, responseCount);
        this.percentages = percentages;
        this.modeOption = modeOption;
    }

    public Map<Object, Double> getPercentages() {
        return percentages;
    }

    public Object getModeOption() {
        return modeOption;
    }
}
