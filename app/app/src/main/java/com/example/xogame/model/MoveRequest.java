package com.example.xogame.model;

import java.io.Serializable;

public class MoveRequest implements Serializable {
    private int gameId;
    private int tournamentId;
    private int moveNumber;
    private String playerSymbol;
    private int row;
    private int col;
    private String boardState;
    private String gameStatus;
    private String winner;
    private long timestamp;

    public MoveRequest() {
        this.timestamp = System.currentTimeMillis();
    }

    public MoveRequest(int gameId, String playerSymbol, int row, int col) {
        this();
        this.gameId = gameId;
        this.playerSymbol = playerSymbol;
        this.row = row;
        this.col = col;
        this.moveNumber = 1;
    }

    public MoveRequest(int tournamentId, int gameId, String playerSymbol, int row, int col) {
        this(gameId, playerSymbol, row, col);
        this.tournamentId = tournamentId;
    }

    public boolean isValid() {
        return row >= 0 && row < 3 && col >= 0 && col < 3 &&
                (playerSymbol.equals("X") || playerSymbol.equals("O"));
    }

    public String getPositionKey() {
        return row + "," + col;
    }

    // Getters et Setters
    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }

    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }

    public int getMoveNumber() { return moveNumber; }
    public void setMoveNumber(int moveNumber) { this.moveNumber = moveNumber; }

    public String getPlayerSymbol() { return playerSymbol; }
    public void setPlayerSymbol(String playerSymbol) { this.playerSymbol = playerSymbol; }

    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }

    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }

    public String getBoardState() { return boardState; }
    public void setBoardState(String boardState) { this.boardState = boardState; }

    public String getGameStatus() { return gameStatus; }
    public void setGameStatus(String gameStatus) { this.gameStatus = gameStatus; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return String.format("Move[tournament=%d, game=%d, player=%s, position=(%d,%d), move=%d]",
                tournamentId, gameId, playerSymbol, row, col, moveNumber);
    }
}