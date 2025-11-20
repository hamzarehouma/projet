package com.server.xogame.util;

public class GameValidator {

    public static String checkWinner(String board) {
        char[] cells = board.toCharArray();

        // Vérifier les lignes
        for (int i = 0; i < 3; i++) {
            if (cells[i*3] != ' ' && cells[i*3] == cells[i*3+1] && cells[i*3] == cells[i*3+2]) {
                return String.valueOf(cells[i*3]);
            }
        }

        // Vérifier les colonnes
        for (int i = 0; i < 3; i++) {
            if (cells[i] != ' ' && cells[i] == cells[i+3] && cells[i] == cells[i+6]) {
                return String.valueOf(cells[i]);
            }
        }

        // Vérifier les diagonales
        if (cells[0] != ' ' && cells[0] == cells[4] && cells[0] == cells[8]) {
            return String.valueOf(cells[0]);
        }
        if (cells[2] != ' ' && cells[2] == cells[4] && cells[2] == cells[6]) {
            return String.valueOf(cells[2]);
        }

        return null;
    }

    public static boolean isBoardFull(String board) {
        return !board.contains(" ");
    }

    public static boolean isValidMove(String board, int position) {
        return position >= 0 && position < 9 && board.charAt(position) == ' ';
    }
}