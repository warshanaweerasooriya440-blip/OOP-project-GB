/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

/**
 *
 * @author pamit
 */
public class PrintingAdminMessage implements AdminMessage { //this will actually come to action, once the number of responses is less than the MinResponses, hence a text file will not get generated.
    @Override
    public void AdminNotifying(String message) {
        System.out.println("This is to notify the admin "+message);
    }
    
}
