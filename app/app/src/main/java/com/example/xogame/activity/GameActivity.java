package com.example.xogame.activity;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.gridlayout.widget.GridLayout;

import com.example.xogame.R;
import com.example.xogame.model.GameSession;
import com.example.xogame.model.TournamentResult;
import com.example.xogame.util.FileHelper;
import com.example.xogame.util.GameLogic;

public class GameActivity extends AppCompatActivity {

    private GameSession gameSession;
    private GridLayout gridLayout;
    private TextView tvGameInfo, tvCurrentPlayer, tvScoreX, tvScoreO, tvDraws;
    private Button[][] cells = new Button[3][3];

    private String playerSymbol;
    private int gameCount;
    private boolean isOnline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        initializeGameSession();
        initializeViews();
        setupGrid();
        updateUI();
    }

    private void initializeGameSession() {
        playerSymbol = getIntent().getStringExtra("playerSymbol");
        gameCount = getIntent().getIntExtra("gameCount", 5);
        isOnline = getIntent().getBooleanExtra("isOnline", false);

        gameSession = new GameSession(gameCount, playerSymbol);
        gameSession.setOnline(isOnline);
    }

    private void initializeViews() {
        gridLayout = findViewById(R.id.gridLayout);
        tvGameInfo = findViewById(R.id.tvGameInfo);
        tvCurrentPlayer = findViewById(R.id.tvCurrentPlayer);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvDraws = findViewById(R.id.tvDraws);
    }

    private void setupGrid() {
        gridLayout.removeAllViews();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                Button cell = new Button(this);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = (int) getResources().getDimension(R.dimen.grid_cell_size);
                params.height = (int) getResources().getDimension(R.dimen.grid_cell_size);
                params.rowSpec = GridLayout.spec(i);
                params.columnSpec = GridLayout.spec(j);
                params.setMargins(
                        (int) getResources().getDimension(R.dimen.grid_spacing),
                        (int) getResources().getDimension(R.dimen.grid_spacing),
                        (int) getResources().getDimension(R.dimen.grid_spacing),
                        (int) getResources().getDimension(R.dimen.grid_spacing)
                );

                cell.setLayoutParams(params);
                cell.setTextSize(24);
                cell.setTag(new int[]{i, j});
                cell.setOnClickListener(v -> onCellClick(v));

                cells[i][j] = cell;
                gridLayout.addView(cell);
            }
        }
    }

    private void onCellClick(View view) {
        int[] position = (int[]) view.getTag();
        int row = position[0];
        int col = position[1];

        String currentPlayer = gameSession.getCurrentPlayer();

        if (gameSession.makeMove(row, col, currentPlayer)) {
            updateCell(row, col, currentPlayer);

            String winner = gameSession.checkWinner();
            if (winner != null) {
                handleGameEnd(winner);
            } else {
                updateCurrentPlayer();
            }
        }
    }

    private void updateCell(int row, int col, String symbol) {
        Button cell = cells[row][col];
        cell.setText(symbol);
        cell.setEnabled(false);

        if (symbol.equals("X")) {
            cell.setTextColor(getResources().getColor(R.color.x_color));
        } else {
            cell.setTextColor(getResources().getColor(R.color.o_color));
        }
    }

    private void updateCurrentPlayer() {
        String nextPlayer = GameLogic.getNextPlayer(gameSession.getCurrentPlayer());
        gameSession.setCurrentPlayer(nextPlayer);
        tvCurrentPlayer.setText("Tour: " + nextPlayer);
    }

    private void handleGameEnd(String winner) {
        disableAllCells();

        switch (winner) {
            case "X":
                gameSession.setScoreX(gameSession.getScoreX() + 1);
                break;
            case "O":
                gameSession.setScoreO(gameSession.getScoreO() + 1);
                break;
            case "DRAW":
                gameSession.setDraws(gameSession.getDraws() + 1);
                break;
        }

        updateUI();

        showGameResultDialog(winner);
    }

    private void showGameResultDialog(String winner) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_result);

        TextView tvResultTitle = dialog.findViewById(R.id.tvResultTitle);
        TextView tvResultMessage = dialog.findViewById(R.id.tvResultMessage);
        Button btnNextGame = dialog.findViewById(R.id.btnNextGame);
        Button btnSaveTournament = dialog.findViewById(R.id.btnSaveTournament);
        Button btnBackToHome = dialog.findViewById(R.id.btnBackToHome);

        switch (winner) {
            case "X":
                tvResultMessage.setText("Le joueur X a gagné !");
                break;
            case "O":
                tvResultMessage.setText("Le joueur O a gagné !");
                break;
            case "DRAW":
                tvResultMessage.setText("Match nul !");
                break;
        }

        btnNextGame.setOnClickListener(v -> {
            dialog.dismiss();
            if (gameSession.isTournamentOver()) {
                showTournamentResult();
            } else {
                nextGame();
            }
        });

        btnSaveTournament.setOnClickListener(v -> {
            saveTournamentResult();
            dialog.dismiss();
            showTournamentResult();
        });

        btnBackToHome.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        if (gameSession.isTournamentOver()) {
            btnNextGame.setVisibility(View.GONE);
            tvResultTitle.setText("Tournoi terminé !");
        }

        dialog.show();
    }

    private void showTournamentResult() {
        String tournamentWinner = gameSession.getTournamentWinner();
        String message = String.format(
                "Score final:\n\nX: %d\nO: %d\nNuls: %d\n\nVainqueur: %s",
                gameSession.getScoreX(),
                gameSession.getScoreO(),
                gameSession.getDraws(),
                getWinnerText(tournamentWinner)
        );

        new AlertDialog.Builder(this)
                .setTitle("Résultat du tournoi")
                .setMessage(message)
                .setPositiveButton("Sauvegarder", (dialog, which) -> saveTournamentResult())
                .setNegativeButton("Accueil", (dialog, which) -> finish())
                .show();
    }

    private String getWinnerText(String winner) {
        switch (winner) {
            case "X": return "Joueur X";
            case "O": return "Joueur O";
            case "DRAW": return "Égalité";
            default: return "Inconnu";
        }
    }

    private void nextGame() {
        gameSession.nextGame();
        resetGrid();
        updateUI();
    }

    private void resetGrid() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                cells[i][j].setText("");
                cells[i][j].setEnabled(true);
            }
        }
    }

    private void disableAllCells() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                cells[i][j].setEnabled(false);
            }
        }
    }

    private void updateUI() {
        tvGameInfo.setText(String.format("Partie %d / %d",
                gameSession.getCurrentGameNumber(), gameSession.getTotalGames()));
        tvCurrentPlayer.setText("Tour: " + gameSession.getCurrentPlayer());
        tvScoreX.setText("X: " + gameSession.getScoreX());
        tvScoreO.setText("O: " + gameSession.getScoreO());
        tvDraws.setText("Nuls: " + gameSession.getDraws());
    }

    private void saveTournamentResult() {
        TournamentResult result = new TournamentResult(
                gameSession.getScoreX(),
                gameSession.getScoreO(),
                gameSession.getDraws(),
                gameSession.getTotalGames(),
                gameSession.getTournamentWinner()
        );
        result.setOnline(isOnline);

        FileHelper.saveTournamentResult(this, result);
        Toast.makeText(this, "Tournoi sauvegardé !", Toast.LENGTH_SHORT).show();
    }
}