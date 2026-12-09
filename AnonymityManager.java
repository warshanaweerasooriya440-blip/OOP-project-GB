/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

import java.util.ArrayList;
import java.util.Collections; 
//the collections. this is done to shuffle the response IDs, incase if someone sees the order the feedback was responded to (in a smaller group of students), the anonymity wont be ensured.
import java.util.List;
/**
 *
 * @author pamit
 */

//AnonymityManager is the one class that decides whether the person who submits the access code is eligible to proceed and whether the responses in a text file should be released or not.

public class AnonymityManager {
    private final CodeRepository codeRepository;
    private final ResponseRepository responseRepository;
    private final AdminMessage message;
    private final int MinResponses;
    
    public AnonymityManager(CodeRepository codeRepository,ResponseRepository responseRepository, AdminMessage message,int MinResponses) {
        this.codeRepository = codeRepository; //code Repository is the process where the code ID has been saved.
        this.responseRepository = responseRepository;
        this.message = message;
        this.MinResponses = MinResponses; //the threshold number of responses, a direct value isnt given into the code, "5" will be given out of the code incase it needs to change.
    }
    
    //synchronized so only one access code can be processed at one time, and hence 2 of the same access codes cannot be plugged in at the same time. Taken by CLAUDE.
    public synchronized void submit(String codeID, FeedbackSession session, List<String> replies) {
        AccessCode code = codeRepository.findByCodeID(codeID); //finding the code by matching the codeID to the existing code IDs.
        if (code == null) { //checking if there is an access code to proceed,if not there will be an interruption in the normal execution with the message printed below.
            throw new IllegalArgumentException("There is no access code here, enter one to proceed");
        }

        if (!code.getSessionID().equals(session.getSessionID())) { //to check if the entered access code belongs to the current session.
            throw new IllegalArgumentException("The access code entered here does not belong to this current session");
        }
        if (code.getUsed()) { //this checks if the access code has been used before.
            throw new IllegalStateException("This access code has already been detected once, hence it cannot be used again.");
        }
        if (!code.Validity()) { //this checks if the access code has expired or not.
            throw new IllegalArgumentException("This access code has expired");
        }
        
        AnonymousResponse response = new AnonymousResponse(session, replies); //Instantiates anonymousResponse.

        // Step 6: kill the code, then store the response (with a SQL database, do both in one transaction)
        code.AssignUsed(); //marks the Access Code instance
        codeRepository.save(code); //saves the used code.
        responseRepository.save(response); //saves the new response and response ID without linking it to the Access Code ID.
    }

    public synchronized List<AnonymousResponse> getReportResponses(FeedbackSession session)
            throws IllegalArgumentException {
        String text;

        List<AnonymousResponse> responses = responseRepository.findBySessionID(session.getSessionID());

        if (responses.size() < MinResponses) { //checking the number of responses, this checks if it has atleast the minimum number of responses for this program to proceed.
            text = "Session " + session.getSessionID() + " has only " + responses.size() //if the number of responses are not sufficient, it prints this message and does not generate the text file.
                    + " responses. Minimum is " + MinResponses + ". No report produced.";
            message.AdminNotifying(text); //calls the admin notifying method introduced in the AdminMessage interface.
            throw new IllegalArgumentException(text); //this is done because there might be an error if number of responses are less, to continue foward it throws an exception.
        }

        // Shuffle the responseIDs so the text file order of responses reveals nothing about who submitted when incase someone sees the order in which the responses were submitted.. This part was taken from CLAUDE.
        List<AnonymousResponse> shuffled = new ArrayList<>(responses);
        Collections.shuffle(shuffled);
        return shuffled;
    }
}