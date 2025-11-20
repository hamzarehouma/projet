package com.server.xogame.model;

import java.util.Date;

public class GameSession {
    private int id;
    private int tournamentId;
    private int gameNumber;
    private String boardState;
    private String currentPlayer;
    private String winner;
    private String status;
    private Date startTime;
    private Date endTime;

    // Constructeurs
    public GameSession() {}

    public GameSession(int tournamentId, int gameNumber) {
        this.tournamentId = tournamentId;
        this.gameNumber = gameNumber;
        this.boardState = "         "; // 9 espaces
        this.currentPlayer = "X";
        this.status = "ongoing";
        this.startTime = new Date();
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }

    public int getGameNumber() { return gameNumber; }
    public void setGameNumber(int gameNumber) { this.gameNumber = gameNumber; }

    public String getBoardState() { return boardState; }
    public void setBoardState(String boardState) { this.boardState = boardState; }

    public String getCurrentPlayer() { return currentPlayer; }
    public void setCurrentPlayer(String currentPlayer) { this.currentPlayer = currentPlayer; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }

    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }
}