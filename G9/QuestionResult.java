package com.feedback.analysis;

//abstraction
public abstract class QuestionResult {
    //Encapsulation
    private String questionID;
    private int responseCount;
    
    public QuestionResult(String questionID, int responseCount){
        this.questionID = questionID;
        this.responseCount = responseCount;
}
    //Getter methods to access private variables
    public String getQuestionID(){return questionID;}
    public int getResponseCount(){return responseCount;}
}
