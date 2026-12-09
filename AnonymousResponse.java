/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID; //taken from CLAUDE.

//UUIDs generate a random ID as a response ID, that way each time a response is given by a student, a random response ID is assigned to it to ensure the anonymity.
//UUIDs have a combination of 2^128 different IDs generated, hence a repetition of ID is almost impossible.

//the variables were seperated made in a different class called FeedbackSession, as the feedback is not my part to be made.
//hence that class was made as a place holder to complete my code.

/**
 *
 * @author pamit
 */
public class AnonymousResponse {
    private final String responseID;   // a new variable created to adress the anonymity of the response.
    private final String sessionID; //the same variables as in "FeedbackSession"
    private final String moduleCode;
    private final int year;
    private final String LIC;
    private final List<String> replies; //store the students replies which are (one text per entry) in a list called replies.
    
    public AnonymousResponse(FeedbackSession session, List<String> replies) {
        
        this.sessionID = session.getSessionID();
        this.moduleCode = session.getModuleCode();
        this.year = session.ReturnYear();
        this.LIC = session.getLIC();
        this.replies = List.copyOf(replies); //this saves a firm COPY of the list instead of the original. Without having the copy, the reply would hold the same response list the student still has. CLAUDE
        //this makes a concrete copy of the replies, meaning it cannot be mutable after wards in that specific copy that was saved.
        
        if (session == null) {
            throw new IllegalArgumentException("The sessionID, moduleCode, year, and LIC cannot be empty");
        }
        if (replies == null) {
            throw new IllegalArgumentException("A students response cannot be empty. It needs to contain atleast 1 letter in it");
        }
        
        this.responseID = UUID.randomUUID().toString(); //for a unique response ID to be created to ensure anonymity of the student. CLAUDE.
        }
    
    public String getResponseID() { 
        return responseID; 
    }
    
    public String getSessionID() { 
        return sessionID; 
    }
    
    public String getModuleCode() { 
        return moduleCode; 
    }
    
    public int getLevel() { 
        return year; 
    }
    
    public String getLIC() { 
        return LIC; 
    }
    
    public List<String> GetListOfReplies() { 
        return replies; 
    }
}

