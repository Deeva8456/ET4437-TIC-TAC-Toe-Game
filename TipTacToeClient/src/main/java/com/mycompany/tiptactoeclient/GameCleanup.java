/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tiptactoeclient;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.Duration;

/**
 *
 * @author super
 */
public class GameCleanup {
    private final WebServiceClient client;
    //deletes game after 15 mins of no one joining
    private static final int EXPIRY_MINUTES = 15;
    
    public GameCleanup(WebServiceClient client){
    this.client = client;
    }
    
    public void deleteExpiredGames(int userId){
        //get open game belonging to user
    String result = client.showMyOpenGames(userId);
    //return if no open games
    if(result == null || result.isBlank()|| result.equals("ERROR-NOGAMES")){
    return;
    }
    
    if(result.startsWith("ERROR")){
    throw new IllegalStateException(result);
    }
    //seperate game to individual rows
    String[] games = result.split("\\R");
    
    for(String game : games){
        //Split each game into its details
    String[] details = game.split(",",3);
    
    if(details.length != 3){
    continue;
    }
    // get the game Id
    int gameId = Integer.parseInt(details[0].trim());
    //convert the timestamp into a date and time
    LocalDateTime createdAt = Timestamp.valueOf(details[2].trim()).toLocalDateTime();
    // calculate how long the game has been open
    long minutes = Duration.between(createdAt, LocalDateTime.now()).toMinutes();
    //check if 15 minutes have passed
    if (minutes >= EXPIRY_MINUTES){
     String state = client.getGameState(gameId);
     //make sure nobody has joined the game
     if(!"-1".equals(state)){
         continue;
     }
     //delete the expire game
     String deleteResult = client.deleteGame(gameId,userId);
     //print the deletion result
     if ("1".equals(deleteResult)){
     System.out.println("Expired game deleted: "+gameId);
     }else if (!"ERROR-GAMESTARTED".equals(deleteResult)){
     System.out.println("could not delete game: "+deleteResult);
     }
    }
    }
    
    }
    }

