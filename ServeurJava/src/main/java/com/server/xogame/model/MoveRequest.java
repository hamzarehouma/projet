package com.server.xogame.model;

public class MoveRequest {
    private int gameId;
    private String player;
    private int position;

    // Constructeurs
    public MoveRequest() {}

    public MoveRequest(int gameId, String player, int position) {
        this.gameId = gameId;
        this.player = player;
        this.position = position;
    }

    // Getters et Setters
    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }

    public String getPlayer() { return player; }
    public void setPlayer(String player) { this.player = player; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
}