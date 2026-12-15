/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

import java.util.ArrayList;

/**
 *
 * @author pamit
 */

//these are the access codes which were randomly generated and then printed out to students.
//before handing them out to students, those access codes need to be stored in the server, hence this is the code that proves that.

public class SavedCodeRepository implements CodeRepository { //this class will save the access codes in the server.
    private final ArrayList<AccessCode> codes = new ArrayList<>(); //an array list has to be initialized to hold all the codes. Its in an array list as it has 
    
    @Override
    public AccessCode findByCodeID(String codeID) {
        for (AccessCode code : codes) { //this checks every code in the list, once a access code has been entered.
            if (code.getCodeID().equals(codeID)) {
                return code; //once the access code is found in the server after matching it with the student enters, it returns that code meaning the code has been found.
            }
        }
        
        return null;
    }
    
    @Override
    public void save(AccessCode code) {
        for (int i = 0; i<(codes.size());i++){ //this loop will check the stored code with the text that was entered to see if it was the same.
            if (codes.get(i).getCodeID().equals(code.getCodeID())) { //this was taken from CLAUDE.
                codes.set(i,code); //if the checked code is already there, it gets replaced with the one entered, that way its ensured of no duplicacy.
                return;
            }
        }
        codes.add(code); //if no match was found with the same characters of the access code, it adds that particular access code to the array list.
    }
 
}
