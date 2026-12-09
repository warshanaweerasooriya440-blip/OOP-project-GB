/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

import java.util.List; //acts as a placeholder
import java.util.ArrayList; //when the values suitable for a list need to be added, it needs to be added to the array list.
import java.util.Random;
/**
 *
 * @author pamit
 */

//this program is made to store the response IDs in the server as a response is created.
public class SavedResponseRepository implements ResponseRepository { 
    private final ArrayList <AnonymousResponse> responses = new ArrayList<>(); //all responses given out by a particular student will be inside a sspecific response ID, which gets stored in a mutable list.
    
    Random random = new Random(); //to instantiate the random function
    
    @Override
    public void save(AnonymousResponse response) { //this method is to coordinate the response to that particular question.
        int position = random.nextInt(responses.size() + 1); //this line stores the responses given out in the particular order starting from 0 till (number of responses - 1).
        responses.add(position, response); //assign the response to the particular spot, so all responses will be in the order that it was answered.
        
        //the above 2 lines were looked at with CLAUDE.
    }
    
    @Override
    public List<AnonymousResponse> findBySessionID(String sessionID) {
         List<AnonymousResponse> result = new ArrayList<>(); //this list will collect all the matching responses corresponding with the system.
        
         //this part of the code is CLAUDE.
        for (AnonymousResponse response : responses) { //this loop checks all the responses individually.
            if (response.getSessionID().equals(sessionID)) {
                result.add(response);   // if it matches then it is kept, if not it is neglected.
            }
        }

        return result;
    }
}
