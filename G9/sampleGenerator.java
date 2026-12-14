package com.feedback.analysis;

import java.util.ArrayList;
import java.util.List;

//Builds a sample list of 40 ratings (1 to 5) for Question 1 with a fixed distribution
public class sampleGenerator {

    public static List<Integer> Q1Ratings(){
        //Initalize list to hold rating scores
        List<Integer> ratings = new ArrayList<>();
        //5 ratings - count 25
        for (int i = 0; i < 25; i++){
            ratings.add(5);
        }
        //4 ratings - count 5
        for (int i = 0; i < 5; i++) {
            ratings.add(4);
        }
        //3 ratings - count 5
        for(int i = 0; i < 5; i++) {
            ratings.add(3);
        }
        //2 ratings - count 3
        for(int i = 0; i < 3; i++) {
            ratings.add(2);
        }
        //1 ratings - count 2
        for(int i = 0; i < 2; i++) {
            ratings.add(1);
        }
        return ratings;
    }
}
//25+5+5+3+2 = 40 (for 40 students)