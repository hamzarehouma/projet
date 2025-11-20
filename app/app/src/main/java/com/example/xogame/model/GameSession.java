package com.example.xogame.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GameSession implements Serializable {
    private int tournamentId;
    private int currentGameNumber;
    private int totalGames;
    private int scoreX;
    private int scoreO;
    private int draws;
    private String playerSymbol;
    private String currentPlayer;
    private String[][] board;
    private List<MoveRequest> moveHistory;
    private boolean isOnline;
    private String opponentName;
    private String tournamentStatus;
    private long startTime;
    private long endTime;

    public GameSession(int totalGames, String playerSymbol) {
        this.totalGames = totalGames;
        this.playerSymbol = playerSymbol;
        this.currentGameNumber = 1;
        this.scoreX = 0;
        this.scoreO = 0;
        this.draws = 0;
        this.currentPlayer = "X";
        this.board = new String[3][3];
        this.moveHistory = new ArrayList<>();
        this.tournamentStatus = "IN_PROGRESS";
        this.startTime = System.currentTimeMillis();
        initializeBoard();
    }

    private void initializeBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = "";
            }
        }
    }

    public boolean makeMove(int row, int col, String symbol) {
        if (row < 0 || row >= 3 || col < 0 || col >= 3 || !board[row][col].isEmpty()) {
            return false;
        }

        board[row][col] = symbol;
        MoveRequest move = new MoveRequest(tournamentId, currentGameNumber, symbol, row, col);
        move.setMoveNumber(moveHistory.size() + 1);
        move.setBoardState(boardToString());
        moveHistory.add(move);

        currentPlayer = symbol.equals("X") ? "O" : "X";
        return true;
    }

    public String checkWinner() {
        // Vérifier les lignes
        for (int i = 0; i < 3; i++) {
            if (!board[i][0].isEmpty() &&
                    board[i][0].equals(board[i][1]) &&
                    board[i][1].equals(board[i][2])) {
                return board[i][0];
            }
        }

        // Vérifier les colonnes
        for (int i = 0; i < 3; i++) {
            if (!board[0][i].isEmpty() &&
                    board[0][i].equals(board[1][i]) &&
                    board[1][i].equals(board[2][i])) {
                return board[0][i];
            }
        }

        // Vérifier les diagonales
        if (!board[0][0].isEmpty() &&
                board[0][0].equals(board[1][1]) &&
                board[1][1].equals(board[2][2])) {
            return board[0][0];
        }
        if (!board[0][2].isEmpty() &&
                board[0][2].equals(board[1][1]) &&
                board[1][1].equals(board[2][0])) {
            return board[0][2];
        }

        // Vérifier match nul
        if (isBoardFull()) {
            return "DRAW";
        }

        return null;
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private String boardToString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                sb.append(board[i][j].isEmpty() ? "-" : board[i][j]);
                if (j < 2) sb.append(",");
            }
            if (i < 2) sb.append(";");
        }
        return sb.toString();
    }

    public void updateScore(String winner) {
        switch (winner) {
            case "X":
                scoreX++;
                break;
            case "O":
                scoreO++;
                break;
            case "DRAW":
                draws++;
                break;
        }
    }

    public void resetBoard() {
        initializeBoard();
        moveHistory.clear();
        currentPlayer = "X";
    }

    public void nextGame() {
        currentGameNumber++;
        resetBoard();
    }

    public boolean isTournamentOver() {
        return currentGameNumber > totalGames;
    }

    public void finishTournament() {
        this.tournamentStatus = "COMPLETED";
        this.endTime = System.currentTimeMillis();
    }

    public String getTournamentWinner() {
        if (scoreX > scoreO) return "X";
        if (scoreO > scoreX) return "O";
        return "DRAW";
    }

    public String getTournamentDuration() {
        long duration = (endTime > 0 ? endTime : System.currentTimeMillis()) - startTime;
        long minutes = (duration / 1000) / 60;
        long seconds = (duration / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public int getTotalMoves() {
        return moveHistory.size();
    }

    public MoveRequest getLastMove() {
        return moveHistory.isEmpty() ? null : moveHistory.get(moveHistory.size() - 1);
    }

    // Getters et Setters
    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }

    public int getCurrentGameNumber() { return currentGameNumber; }
    public void setCurrentGameNumber(int currentGameNumber) { this.currentGameNumber = currentGameNumber; }

    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }

    public int getScoreX() { return scoreX; }
    public void setScoreX(int scoreX) { this.scoreX = scoreX; }

    public int getScoreO() { return scoreO; }
    public void setScoreO(int scoreO) { this.scoreO = scoreO; }

    public int getDraws() { return draws; }
    public void setDraws(int draws) { this.draws = draws; }

    public String getPlayerSymbol() { return playerSymbol; }
    public void setPlayerSymbol(String playerSymbol) { this.playerSymbol = playerSymbol; }

    public String getCurrentPlayer() { return currentPlayer; }
    public void setCurrentPlayer(String currentPlayer) { this.currentPlayer = currentPlayer; }

    public String[][] getBoard() { return board; }
    public void setBoard(String[][] board) { this.board = board; }

    public List<MoveRequest> getMoveHistory() { return moveHistory; }
    public void setMoveHistory(List<MoveRequest> moveHistory) { this.moveHistory = moveHistory; }

    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { isOnline = online; }

    public String getOpponentName() { return opponentName; }
    public void setOpponentName(String opponentName) { this.opponentName = opponentName; }

    public String getTournamentStatus() { return tournamentStatus; }
    public void setTournamentStatus(String tournamentStatus) { this.tournamentStatus = tournamentStatus; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }

    public String getGameInfo() {
        return String.format("Partie %d/%d", currentGameNumber, totalGames);
    }

    public String getScoreInfo() {
        return String.format("X:%d O:%d Nuls:%d", scoreX, scoreO, draws);
    }
}