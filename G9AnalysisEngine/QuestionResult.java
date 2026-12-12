package com.feedback.analysis;

public abstract class QuestionResult {
    private String questionID;
    private int responseCount;
    
    public QuestionResult(String questionID, int responseCount){
        this.questionID = questionID;
        this.responseCount = responseCount;
}
    public String getQuestionID(){return questionID;}
    public int getResponseCount(){return responseCount;}
}
