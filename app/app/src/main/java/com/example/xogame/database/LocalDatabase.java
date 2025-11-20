package com.example.xogame.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.xogame.model.TournamentResult;

@Database(entities = {TournamentResult.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class LocalDatabase extends RoomDatabase {

    private static LocalDatabase instance;

    public abstract TournamentDao tournamentDao();

    public static synchronized LocalDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    LocalDatabase.class, "xo_tournament_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}