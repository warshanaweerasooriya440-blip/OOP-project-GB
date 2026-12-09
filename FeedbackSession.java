/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

/**
 *
 * @author pamit
 */
public class FeedbackSession {
    private final String sessionID; //it is assigned a string as session IDs have both letters and numbers
    private final String moduleCode; //it is assigned a string as module codes have both letters and numbers
    private final int year;
    private final String LIC; //the identification for the lecturer in charge.
    private final String semester;
    
    public FeedbackSession(String sessionID, String moduleCode, int year, String LIC, String semester) {
        this.sessionID = sessionID;
        this.moduleCode = moduleCode;
        this.year = year;
        this.LIC = LIC;
        this.semester = semester; //use 'this' function to make them accessible to dynamic binding.
        
        if (sessionID == null) { //since this variable was declared again here to the feedback mechanism, it needs to be checked again if it is empty
            throw new IllegalArgumentException("Session ID needs to be filled");
        }
        if (moduleCode == null) { //there needs to be a module code to proceed forward, if not, the normal execution will get interrupted with the error message
            throw new IllegalArgumentException("Module code needs to be filled");
        }
        if (LIC == null) { //there needs to be a Lecturer In Charge ID to proceed forward, if not, the normal execution will get interrupted with the error message
            throw new IllegalArgumentException("There needs to be a LIC ID");
        }
    }
    
    //not overriden as overriding can occur only between the party of the main class and derived class, or interface and implements.
    public String getSessionID() { //to return the session ID
        return sessionID; 
    }
    public String getModuleCode() { //to return the module code
        return moduleCode; 
    }
    public int ReturnYear() { //to return the academic year
        return year; 
    }
    public String getLIC() { //to return the lecturers ID
        return LIC; 
    }
    public String getSemester() { //to return the academic semester
        return semester; 
    } 
}
