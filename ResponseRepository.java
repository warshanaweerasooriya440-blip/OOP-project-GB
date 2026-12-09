/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.anonymity;

import java.util.List;

/**
 *
 * @author pamit
 */

//since the access code gets saved, the response code gets saved as well. The same logic as the CodeRepository was used here.
public interface ResponseRepository {
    void save(AnonymousResponse response);
    
    List <AnonymousResponse> findBySessionID(String sessionID);
}
