package com.example.xogame.util;

import android.content.Context;
import android.util.Log;

import com.example.xogame.model.TournamentResult;

import java.io.*;

public class FileHelper {
    private static final String TAG = "FileHelper";
    private static final String TOURNAMENT_FILE = "last_tournament.dat";

    public static void saveTournamentResult(Context context, TournamentResult result) {
        try (FileOutputStream fos = context.openFileOutput(TOURNAMENT_FILE, Context.MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(result);
            Log.d(TAG, "Tournament result saved: " + result.toString());
        } catch (IOException e) {
            Log.e(TAG, "Error saving tournament result", e);
        }
    }

    public static TournamentResult loadTournamentResult(Context context) {
        try (FileInputStream fis = context.openFileInput(TOURNAMENT_FILE);
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            TournamentResult result = (TournamentResult) ois.readObject();
            Log.d(TAG, "Tournament result loaded: " + result.toString());
            return result;
        } catch (IOException | ClassNotFoundException e) {
            Log.d(TAG, "No saved tournament found");
            return null;
        }
    }

    public static boolean hasSavedTournament(Context context) {
        File file = new File(context.getFilesDir(), TOURNAMENT_FILE);
        return file.exists();
    }

    public static void deleteTournamentFile(Context context) {
        File file = new File(context.getFilesDir(), TOURNAMENT_FILE);
        if (file.exists()) {
            boolean deleted = file.delete();
            Log.d(TAG, "Tournament file deleted: " + deleted);
        }
    }
}