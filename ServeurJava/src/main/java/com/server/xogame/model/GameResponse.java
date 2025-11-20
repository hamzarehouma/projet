package com.server.xogame.model;

public class GameResponse {
    private boolean success;
    private String message;
    private String boardState;
    private String currentPlayer;
    private String winner;
    private String gameStatus;
    private int gameId;

    // Constructeurs
    public GameResponse() {}

    public GameResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // Getters et Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getBoardState() { return boardState; }
    public void setBoardState(String boardState) { this.boardState = boardState; }

    public String getCurrentPlayer() { return currentPlayer; }
    public void setCurrentPlayer(String currentPlayer) { this.currentPlayer = currentPlayer; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public String getGameStatus() { return gameStatus; }
    public void setGameStatus(String gameStatus) { this.gameStatus = gameStatus; }

    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }
}
