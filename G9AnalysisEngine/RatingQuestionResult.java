package com.feedback.analysis;

import java.util.Map;
/*Maps represents how much the rating occured as a percentage usually.
Example, 1 Rating occured 34% from all the answers.
Map<K, V>
K - key type, V - Value type
*/
public class RatingQuestionResult extends QuestionResult {
    //Private and final becuase these cant be reassigned after construction.
    private final double mean;
    private final double median;
    private final int mode;
    private final double standardDeviation;
    private final Map<Integer, Double> distribution;
    /*Integer represents the rating value and Double represents the fractional
    or percentage value
    */
    
    public RatingQuestionResult(String questionID, int responseCount, double mean,
                                double median, int mode, double standardDeviation,
                                Map<Integer, Double> distribution){
        super(questionID, responseCount);
        this.mean = mean;
        this.median = median;
        this.mode = mode;
        this. standardDeviation = standardDeviation;
        this.distribution = distribution;
    }
    public double getMean(){return mean;}
    public double getMedian(){return median;}
    public int getMode(){return mode;}
    public double standardDeviation(){return standardDeviation;}
    public Map<Integer, Double> getDistribution(){return distribution;}   
}
