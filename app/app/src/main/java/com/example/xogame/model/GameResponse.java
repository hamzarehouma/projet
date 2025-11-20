package com.example.xogame.model;

import java.io.Serializable;
import java.util.List;

public class GameResponse implements Serializable {
    private boolean success;
    private String message;
    private String boardState;
    private String currentPlayer;
    private String gameStatus;
    private String winner;
    private int gameId;
    private int tournamentId;
    private int moveNumber;
    private List<MoveRequest> moveHistory;
    private int scoreX;
    private int scoreO;
    private int draws;
    private int currentGameNumber;
    private int totalGames;
    private long timestamp;

    public static final String ERROR_INVALID_MOVE = "INVALID_MOVE";
    public static final String ERROR_GAME_OVER = "GAME_OVER";
    public static final String ERROR_NOT_YOUR_TURN = "NOT_YOUR_TURN";
    public static final String ERROR_SERVER = "SERVER_ERROR";

    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_X_WON = "X_WON";
    public static final String STATUS_O_WON = "O_WON";
    public static final String STATUS_DRAW = "DRAW";
    public static final String STATUS_COMPLETED = "COMPLETED";

    public GameResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public GameResponse(boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
    }

    public static GameResponse success(String message) {
        return new GameResponse(true, message);
    }

    public static GameResponse error(String message) {
        return new GameResponse(false, message);
    }

    public static GameResponse moveAccepted(MoveRequest move) {
        GameResponse response = new GameResponse(true, "Mouvement accepté");
        response.setGameId(move.getGameId());
        response.setTournamentId(move.getTournamentId());
        response.setMoveNumber(move.getMoveNumber());
        response.setBoardState(move.getBoardState());
        return response;
    }

    public static GameResponse gameOver(String winner, String boardState) {
        GameResponse response = new GameResponse(true, "Partie terminée");
        response.setGameStatus(STATUS_COMPLETED);
        response.setWinner(winner);
        response.setBoardState(boardState);

        if ("X".equals(winner)) {
            response.setMessage("Le joueur X a gagné !");
        } else if ("O".equals(winner)) {
            response.setMessage("Le joueur O a gagné !");
        } else {
            response.setMessage("Match nul !");
        }

        return response;
    }

    public boolean isGameOver() {
        return STATUS_COMPLETED.equals(gameStatus) ||
                STATUS_X_WON.equals(gameStatus) ||
                STATUS_O_WON.equals(gameStatus) ||
                STATUS_DRAW.equals(gameStatus);
    }

    public boolean isSuccessful() {
        return success;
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

    public String getGameStatus() { return gameStatus; }
    public void setGameStatus(String gameStatus) { this.gameStatus = gameStatus; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }

    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }

    public int getMoveNumber() { return moveNumber; }
    public void setMoveNumber(int moveNumber) { this.moveNumber = moveNumber; }

    public List<MoveRequest> getMoveHistory() { return moveHistory; }
    public void setMoveHistory(List<MoveRequest> moveHistory) { this.moveHistory = moveHistory; }

    public int getScoreX() { return scoreX; }
    public void setScoreX(int scoreX) { this.scoreX = scoreX; }

    public int getScoreO() { return scoreO; }
    public void setScoreO(int scoreO) { this.scoreO = scoreO; }

    public int getDraws() { return draws; }
    public void setDraws(int draws) { this.draws = draws; }

    public int getCurrentGameNumber() { return currentGameNumber; }
    public void setCurrentGameNumber(int currentGameNumber) { this.currentGameNumber = currentGameNumber; }

    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return String.format("GameResponse[success=%s, status=%s, winner=%s, message=%s]",
                success, gameStatus, winner, message);
    }
}