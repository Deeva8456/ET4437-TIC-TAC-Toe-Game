/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tiptactoeclient;

/**
 *
 * @author super
 */
public class GameController {
    private final WebServiceClient client;
    
    public GameController(WebServiceClient client){
        //inititalise web service connection
    this.client = client;
    }
    
    public int createGame(int userId){
    String result = client.newGame(userId);
    //check service errors
    if (result == null || result.startsWith("error")){
    throw new IllegalStateException("Could not create game: "+result);
    }
    //convert returned game id to an int
    return Integer.parseInt(result.trim());
}
    
    public void joinGame(int userId, int gameId){
        //check if game is still available
    String state = client.getGameState(gameId);
    
    if(!"-1".equals(state.trim())){
    throw new IllegalStateException("this game is no longer available");
    }
    //retrieve the game board
    String board = client.getBoard(gameId);
    
    if ("ERROR-NOMOVES".equals(board.trim())){
    throw new IllegalStateException("could not retrieve game board");
    }
    
    //join game through the web service
    String result = client.joinGame(userId,gameId);
    
    if(!"1".equals(result.trim())){
throw new IllegalStateException("could not join game: "+result);
}
    }
}

