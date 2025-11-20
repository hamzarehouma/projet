package com.example.xogame.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.xogame.database.Converters;

import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "tournament_results")
@TypeConverters(Converters.class)
public class TournamentResult implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int scoreX;
    private int scoreO;
    private int draws;
    private int totalGames;
    private String winner;
    private Date savedDate;
    private boolean isOnline;
    private String playerXName;
    private String playerOName;
    private long duration;
    private int tournamentId;

    public TournamentResult() {
        this.savedDate = new Date();
    }

    public TournamentResult(int scoreX, int scoreO, int draws, int totalGames, String winner) {
        this();
        this.scoreX = scoreX;
        this.scoreO = scoreO;
        this.draws = draws;
        this.totalGames = totalGames;
        this.winner = winner;
    }

    public String getWinnerText() {
        if (winner == null) return "Non déterminé";

        switch (winner) {
            case "X":
                return playerXName != null ? "Victoire de " + playerXName : "Victoire du joueur X";
            case "O":
                return playerOName != null ? "Victoire de " + playerOName : "Victoire du joueur O";
            case "DRAW": return "Égalité";
            default: return "Résultat inconnu";
        }
    }

    public String getDurationFormatted() {
        long minutes = (duration / 1000) / 60;
        long seconds = (duration / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getScoreX() { return scoreX; }
    public void setScoreX(int scoreX) { this.scoreX = scoreX; }

    public int getScoreO() { return scoreO; }
    public void setScoreO(int scoreO) { this.scoreO = scoreO; }

    public int getDraws() { return draws; }
    public void setDraws(int draws) { this.draws = draws; }

    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public Date getSavedDate() { return savedDate; }
    public void setSavedDate(Date savedDate) { this.savedDate = savedDate; }

    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { isOnline = online; }

    public String getPlayerXName() { return playerXName; }
    public void setPlayerXName(String playerXName) { this.playerXName = playerXName; }

    public String getPlayerOName() { return playerOName; }
    public void setPlayerOName(String playerOName) { this.playerOName = playerOName; }

    public long getDuration() { return duration; }
    public void setDuration(long duration) { this.duration = duration; }

    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }

    @Override
    public String toString() {
        return String.format("Tournoi #%d: X=%d, O=%d, Nuls=%d/%d, Vainqueur=%s",
                id, scoreX, scoreO, draws, totalGames, getWinnerText());
    }
}