package com.feedback.analysis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

//Inheritance
public class RatingAnalysis extends BaseAnalysis<Integer> {
    
    public double mean(List<Integer> values) throws noResponseException{
        if (values == null || values.size() == 0){
            throw new noResponseException("List is empty!");
        }
        //mean = sum of all elements / element count
        double sum = 0; 
        for (int value: values){
            sum += value;
        }
        double mean = sum / values.size();
        return mean;
    }    
    public double median(List<Integer> values) throws noResponseException{
        if (values == null || values.size() == 0){
            throw new noResponseException("List is empty!");
        }
        /*copies values into a new arraylist called ordered to sort it to find 
        median and keep the original array unchanged
        */
        List<Integer> ordered = new ArrayList<>(values);
        Collections.sort(ordered);
        int size = ordered.size();
        
        //if the size of the dataset is odd
        if(size % 2 == 1) {
            return ordered.get(size/2);
        }
        //if the size of the dataset is even
        //Median = (value at position (n/2) + value at position ((n/2)-1)) / 2
        else {
            return (ordered.get(size/2) + ordered.get(size/2 - 1)) / 2.0;
        }
    }
    public double stDev(List<Integer> values) throws noResponseException{
        if (values == null || values.size() == 0){
            throw new noResponseException("List is empty!");
        }
        
        //Population standard deviation = Root((sigma(Xi - u)^2) / N)
        double u = mean(values);
        double XiUdifference = 0;
        for (int value : values){
            XiUdifference += Math.pow((value - u),2);
        }
        double variance = XiUdifference / values.size();
        return Math.sqrt(variance);
    }
    //Polymorphism
    @Override
    public RatingQuestionResult analyze(String questionID, List<Integer> answers) throws noResponseException{
        if (answers == null || answers.size() == 0){
            throw new noResponseException("List is empty!");
        }
        
        double calculateMean = mean(answers);
        double calculateMedian = median(answers);
        double calculateStDev = stDev(answers);
        int calculateMode = mode(answers);
        Map<Integer, Double> distribution = percentage(answers);
        
        return new RatingQuestionResult(questionID, answers.size(), calculateMean,
                                        calculateMedian, calculateMode, calculateStDev,
                                        distribution);
    }
}

