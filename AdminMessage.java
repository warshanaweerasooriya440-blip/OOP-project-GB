/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

/**
 *
 * @author pamit
 */
public interface AdminMessage { //the purpose of this interface is a foundation to notify the admin if there are too less responses, hence a text file would not get created.
    public void AdminNotifying(String message);
    
}
