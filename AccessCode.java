/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.anonymity;

/**
 *
 * @author pamit
 */

//the throws are used so that if an error is there for the current process, if will create an exception for that error and proceed with printed a specific message letting it know the error.
//the base foundation for the access codes.
public abstract class AccessCode { //main program for the access code.
    
    private final String CodeID;
    private final String SessionID;
    private boolean Used; //to check its eligibility to be used.
    
    public AccessCode(String CodeID, String SessionID){
        this.CodeID = CodeID;
        this.SessionID = SessionID; //this is done to maintain dynamic binding, to get values as the code goes
        this.Used = false;
        if (CodeID == null){
            throw new IllegalArgumentException("Code ID cannot be empty"); //if there is no codeID, the normal execution gets interrupt with the error message, logic was from CLAUDE
        }
        if (SessionID == null){
            throw new IllegalArgumentException("SessionID cannot be empty"); //if there is no sessionID, the normal execution gets interrupt with the error message
        }
    }
    
    public String getCodeID(){
        return CodeID;
    }
    
    public String getSessionID() {
        return SessionID;
    }
    
    public boolean getUsed(){
        return Used;
    }
    
    public void AssignUsed(){ //once it has been detected anywhere else, it runs this method, hence the access code cannot be used again.
        this.Used = true;
    }
    
    public boolean Validity() { //to create its validity checking method, should have no body initially.
        return false;
    }
    
}
