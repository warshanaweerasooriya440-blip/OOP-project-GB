package com.feedback.analysis;
import java.util.List;
import java.util.Map;

public class CategoryAnalysis extends BaseAnalysis<Object> {

    @Override
    public CategoryQuestionResult analyze(String questionId, List<Object> answers) throws noResponseException {
        // no answers means nothing to analyse
        if (answers == null || answers.isEmpty()) {
            throw new noResponseException("No responses for question " + questionId);
        }
        // use the shared tools from BaseAnalysis
        Map<Object, Double> pct = percentage(answers);
        Object top = mode(answers);
        // pack the findings into a result object
        return new CategoryQuestionResult(questionId, answers.size(), pct, top);
    }
}