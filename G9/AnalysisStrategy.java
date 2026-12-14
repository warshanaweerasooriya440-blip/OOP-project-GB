package com.feedback.analysis;

import java.util.List;

//Abstraction via interface
public interface AnalysisStrategy<T> {
    QuestionResult analyze (String questionID, List<T> answers) throws noResponseException;
}