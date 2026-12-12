package com.feedback.analysis;

import java.util.ArrayList;
import java.util.List;
        
public class sampleGenerator {

    public static List<Integer> Q1Ratings(){
        List<Integer> ratings = new ArrayList<>();
        for (int i = 0; i < 25; i++){
            ratings.add(5);
        }
        for (int i = 0; i < 5; i++) {
            ratings.add(4);
        }
        for(int i = 0; i < 5; i++) {
            ratings.add(3);
        }
        for(int i = 0; i < 3; i++) {
            ratings.add(2);
        }
        for(int i = 0; i < 2; i++) {
            ratings.add(1);
        }
        return ratings;
    }
}
 