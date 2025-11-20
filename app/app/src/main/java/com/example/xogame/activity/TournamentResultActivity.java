package com.example.xogame.activity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.xogame.R;
import com.example.xogame.database.LocalDatabase;
import com.example.xogame.database.TournamentDao;
import com.example.xogame.model.TournamentResult;
import com.example.xogame.util.FileHelper;

import java.util.List;

public class TournamentResultActivity extends AppCompatActivity {

    private TextView tvTournamentResult;
    private Button btnBack;
    private LocalDatabase database;
    private TournamentDao tournamentDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tournament_result);

        initializeViews();
        setupDatabase();
        loadTournamentResult();
    }

    private void initializeViews() {
        tvTournamentResult = findViewById(R.id.tvTournamentResult);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupDatabase() {
        database = LocalDatabase.getInstance(this);
        tournamentDao = database.tournamentDao();
    }

    private void loadTournamentResult() {
        new AsyncTask<Void, Void, TournamentResult>() {
            @Override
            protected TournamentResult doInBackground(Void... voids) {
                return tournamentDao.getLastTournament();
            }

            @Override
            protected void onPostExecute(TournamentResult result) {
                if (result != null) {
                    displayTournamentResult(result);
                } else {
                    loadFromFile();
                }
            }
        }.execute();
    }

    private void loadFromFile() {
        TournamentResult result = FileHelper.loadTournamentResult(this);
        if (result != null) {
            displayTournamentResult(result);
        } else {
            tvTournamentResult.setText("Aucun tournoi sauvegardé");
        }
    }

    private void displayTournamentResult(TournamentResult result) {
        String resultText = String.format(
                "Dernier tournoi sauvegardé:\n\n" +
                        "Score X: %d\n" +
                        "Score O: %d\n" +
                        "Parties nulles: %d\n" +
                        "Total parties: %d\n\n" +
                        "Vainqueur: %s\n" +
                        "Type: %s",
                result.getScoreX(),
                result.getScoreO(),
                result.getDraws(),
                result.getTotalGames(),
                result.getWinnerText(),
                result.isOnline() ? "En ligne" : "Local"
        );
        tvTournamentResult.setText(resultText);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null) {
            database.close();
        }
    }
}