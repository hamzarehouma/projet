package com.example.xogame.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.xogame.R;
import com.example.xogame.model.TournamentResult;
import com.example.xogame.util.FileHelper;

public class MainActivity extends AppCompatActivity {

    private RadioGroup radioGroupSymbol;
    private Spinner spinnerGameCount;
    private Button btnPlay, btnMultiplayer, btnRules, btnShowScores;

    private String playerSymbol = "X";
    private int gameCount = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupSpinner();
        setupListeners();
    }

    private void initializeViews() {
        radioGroupSymbol = findViewById(R.id.radioGroupSymbol);
        spinnerGameCount = findViewById(R.id.spinnerGameCount);
        btnPlay = findViewById(R.id.btnPlay);
        btnMultiplayer = findViewById(R.id.btnMultiplayer);
        btnRules = findViewById(R.id.btnRules);
        btnShowScores = findViewById(R.id.btnShowScores);
    }

    private void setupSpinner() {
        String[] gameCounts = {"5 parties", "10 parties", "15 parties"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, gameCounts);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGameCount.setAdapter(adapter);
        spinnerGameCount.setSelection(0);
    }

    private void setupListeners() {
        radioGroupSymbol.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioX) {
                playerSymbol = "X";
            } else if (checkedId == R.id.radioO) {
                playerSymbol = "O";
            }
        });

        spinnerGameCount.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: gameCount = 5; break;
                    case 1: gameCount = 10; break;
                    case 2: gameCount = 15; break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnPlay.setOnClickListener(v -> startLocalGame());

        btnMultiplayer.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MultiplayerMenuActivity.class);
            startActivity(intent);
        });

        btnRules.setOnClickListener(v -> showGameRules());

        btnShowScores.setOnClickListener(v -> showSavedScores());
    }

    private void startLocalGame() {
        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        intent.putExtra("playerSymbol", playerSymbol);
        intent.putExtra("gameCount", gameCount);
        intent.putExtra("isOnline", false);
        startActivity(intent);
    }

    private void showGameRules() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.game_rules))
                .setMessage(getString(R.string.game_rules_content))
                .setPositiveButton(getString(R.string.ok), null)
                .show();
    }

    private void showSavedScores() {
        TournamentResult result = FileHelper.loadTournamentResult(this);

        if (result == null) {
            Toast.makeText(this, getString(R.string.no_tournament_saved), Toast.LENGTH_LONG).show();
            return;
        }

        String message = String.format(
                "Dernier tournoi sauvegardé:\n\n" +
                        "Score X: %d\n" +
                        "Score O: %d\n" +
                        "Parties nulles: %d\n" +
                        "Total parties: %d\n\n" +
                        "Vainqueur: %s",
                result.getScoreX(),
                result.getScoreO(),
                result.getDraws(),
                result.getTotalGames(),
                result.getWinnerText()
        );

        new AlertDialog.Builder(this)
                .setTitle("Scores sauvegardés")
                .setMessage(message)
                .setPositiveButton(getString(R.string.ok), null)
                .show();
    }
}