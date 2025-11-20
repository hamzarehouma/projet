package com.example.xogame.util;

public class GameLogic {

    public static String checkWinner(String[][] board) {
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
        if (isBoardFull(board)) {
            return "DRAW";
        }

        return null;
    }

    public static boolean isBoardFull(String[][] board) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isValidMove(String[][] board, int row, int col) {
        return row >= 0 && row < 3 && col >= 0 && col < 3 && board[row][col].isEmpty();
    }

    public static String getNextPlayer(String currentPlayer) {
        return currentPlayer.equals("X") ? "O" : "X";
    }

    public static String boardToString(String[][] board) {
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

    public static String[][] stringToBoard(String boardString) {
        String[][] board = new String[3][3];
        if (boardString == null || boardString.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    board[i][j] = "";
                }
            }
            return board;
        }

        String[] rows = boardString.split(";");
        for (int i = 0; i < 3 && i < rows.length; i++) {
            String[] cells = rows[i].split(",");
            for (int j = 0; j < 3 && j < cells.length; j++) {
                board[i][j] = cells[j].equals("-") ? "" : cells[j];
            }
        }
        return board;
    }
}