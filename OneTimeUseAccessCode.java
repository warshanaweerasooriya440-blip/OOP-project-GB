/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.anonymity;

/**
 *
 * @author pamit
 */
/** A normal code: valid until it is used once. */
public class OneTimeUseAccessCode extends AccessCode {

    public OneTimeUseAccessCode(String codeID, String sessionID) {
        super(codeID, sessionID); //using 'super' to get the values of the main class "access codes" here
    }

    @Override
    public boolean Validity() { //this checks if the access code has been used before 
        if (getUsed()) { //if used, its validity becomes false
            return false;
        }
        else { //if that access code hasnt been detected anywhere before, it is eligible to be used.
            return true;
        }
    }
}