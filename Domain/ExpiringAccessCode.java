/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

import java.time.LocalDate;
/**
 *
 * @author pamit
 */
public class ExpiringAccessCode extends OneTimeUseAccessCode {
       private final LocalDate expiryDate; //this variable was introduced to check whether the QR will be scanned past the date of the response submission (from CLAUDE)

    public ExpiringAccessCode(String codeID, String sessionID, LocalDate expiryDate) {
        super(codeID, sessionID); //access the main class variables with 'super'
        this.expiryDate = expiryDate;
    }

    @Override
    public boolean Validity() { //checks the single use part.
        if (getUsed()) {
            return false; //false represents the validity of the access code
        }
        
        LocalDate today = LocalDate.now(); //checks if the date accessing the code is past the date of response submission.
        if (today.isAfter(expiryDate)){
            return false;
        }
        
        else { //if both of the above commands are not true, then the access code is eligible.
            return true;
        }
    }
}
    

