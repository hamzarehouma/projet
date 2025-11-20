package com.server.xogame.service;

import com.server.xogame.model.GameSession;
import com.server.xogame.model.MoveRequest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {
    private static final String URL = "jdbc:mysql://localhost:3306/xo_game_dbases";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private Connection connection;

    public DatabaseService() {
        initializeConnection();
    }

    private void initializeConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.err.println("Erreur connexion BD: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                initializeConnection();
            }
        } catch (SQLException e) {
            System.err.println("Erreur vérification connexion: " + e.getMessage());
        }
        return connection;
    }

    public int createNewTournament(int totalGames) throws SQLException {
        String sql = "INSERT INTO tournaments (total_games, status) VALUES (?, 'ongoing')";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, totalGames);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }

    public GameSession createNewGame(int tournamentId, int gameNumber) throws SQLException {
        String sql = "INSERT INTO games (tournament_id, game_number, board_state, current_player, status) VALUES (?, ?, ?, 'X', 'ongoing')";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, tournamentId);
            stmt.setInt(2, gameNumber);
            stmt.setString(3, "         "); // Plateau vide
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int gameId = rs.getInt(1);
                return getGameSession(gameId);
            }
        }
        return null;
    }

    public GameSession getGameSession(int gameId) throws SQLException {
        String sql = "SELECT * FROM games WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, gameId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                GameSession game = new GameSession();
                game.setId(rs.getInt("id"));
                game.setTournamentId(rs.getInt("tournament_id"));
                game.setGameNumber(rs.getInt("game_number"));
                game.setBoardState(rs.getString("board_state"));
                game.setCurrentPlayer(rs.getString("current_player"));
                game.setWinner(rs.getString("winner"));
                game.setStatus(rs.getString("status"));
                game.setStartTime(rs.getTimestamp("start_time"));
                game.setEndTime(rs.getTimestamp("end_time"));
                return game;
            }
        }
        return null;
    }

    public void saveMove(MoveRequest moveRequest) throws SQLException {
        String sql = "INSERT INTO moves (game_id, player, position) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, moveRequest.getGameId());
            stmt.setString(2, moveRequest.getPlayer());
            stmt.setInt(3, moveRequest.getPosition());
            stmt.executeUpdate();
        }
    }

    public void updateGameSession(GameSession game) throws SQLException {
        String sql = "UPDATE games SET board_state = ?, current_player = ?, winner = ?, status = ?, end_time = ? WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, game.getBoardState());
            stmt.setString(2, game.getCurrentPlayer());
            stmt.setString(3, game.getWinner());
            stmt.setString(4, game.getStatus());
            stmt.setTimestamp(5, game.getEndTime() != null ? new Timestamp(game.getEndTime().getTime()) : null);
            stmt.setInt(6, game.getId());
            stmt.executeUpdate();
        }
    }

    public void updateTournamentStats(int tournamentId, String result) throws SQLException {
        String updateField = result.equals("X") ? "player_x_wins" :
                result.equals("O") ? "player_o_wins" : "draws";

        String sql = "UPDATE tournaments SET " + updateField + " = " + updateField + " + 1 WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            stmt.executeUpdate();
        }

        // Vérifier si le tournoi est terminé
        checkTournamentCompletion(tournamentId);
    }

    private void checkTournamentCompletion(int tournamentId) throws SQLException {
        String sql = "SELECT total_games, player_x_wins, player_o_wins, draws FROM tournaments WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, tournamentId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int totalGames = rs.getInt("total_games");
                int playedGames = rs.getInt("player_x_wins") + rs.getInt("player_o_wins") + rs.getInt("draws");

                if (playedGames >= totalGames) {
                    // Déterminer le gagnant du tournoi
                    int xWins = rs.getInt("player_x_wins");
                    int oWins = rs.getInt("player_o_wins");
                    String winner = xWins > oWins ? "X" : oWins > xWins ? "O" : "Draw";

                    String updateSql = "UPDATE tournaments SET winner = ?, status = 'completed' WHERE id = ?";
                    try (PreparedStatement updateStmt = getConnection().prepareStatement(updateSql)) {
                        updateStmt.setString(1, winner);
                        updateStmt.setInt(2, tournamentId);
                        updateStmt.executeUpdate();
                    }
                }
            }
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Erreur fermeture connexion BD: " + e.getMessage());
        }
    }
}