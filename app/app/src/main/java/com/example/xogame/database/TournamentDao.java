package com.example.xogame.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.xogame.model.TournamentResult;

import java.util.List;

@Dao
public interface TournamentDao {

    @Insert
    void insert(TournamentResult result);

    @Query("SELECT * FROM tournament_results ORDER BY savedDate DESC")
    List<TournamentResult> getAllTournaments();

    @Query("SELECT * FROM tournament_results WHERE savedDate = (SELECT MAX(savedDate) FROM tournament_results)")
    TournamentResult getLastTournament();

    @Query("DELETE FROM tournament_results")
    void deleteAll();
}