/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

/**
 *
 * @author pamit
 */

//this class is done to store the access code entered by the students, that way it can re check if the access code has been entered twice by one student.
//this idea was taken by CLAUDE along with the variables of what it should store

public interface CodeRepository { //once this interface is implemented, it needs to override both the methods below.
    public void save(AccessCode code); //this is done to save the access code.
         
    AccessCode findByCodeID(String codeID); //this is done to identify an access code by text.    
}
