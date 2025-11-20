package com.example.xogame.activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.gridlayout.widget.GridLayout;

import com.example.xogame.R;
import com.example.xogame.model.GameSession;
import com.example.xogame.model.MoveRequest;
import com.example.xogame.network.NetworkGameService;
import com.example.xogame.network.XMLParser;
import com.example.xogame.util.GameLogic;

public class MultiplayerGameActivity extends AppCompatActivity
        implements NetworkGameService.NetworkCallback {

    private GameSession gameSession;
    private GridLayout gridLayout;
    private TextView tvGameInfo, tvCurrentPlayer, tvScoreX, tvScoreO, tvDraws;
    private Button[][] cells = new Button[3][3];

    private NetworkGameService networkService;
    private String serverIp;
    private int serverPort;
    private boolean isMyTurn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        initializeGameSession();
        initializeNetwork();
        initializeViews();
        setupGrid();
        updateUI();
    }

    private void initializeGameSession() {
        gameSession = new GameSession(1, "X");
        gameSession.setOnline(true);
    }

    private void initializeNetwork() {
        serverIp = getIntent().getStringExtra("serverIp");
        serverPort = getIntent().getIntExtra("serverPort", 8080);

        networkService = new NetworkGameService(serverIp, serverPort, this);
        networkService.connect();
    }

    private void initializeViews() {
        gridLayout = findViewById(R.id.gridLayout);
        tvGameInfo = findViewById(R.id.tvGameInfo);
        tvCurrentPlayer = findViewById(R.id.tvCurrentPlayer);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvDraws = findViewById(R.id.tvDraws);

        tvGameInfo.setText("Partie en ligne");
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
                cell.setEnabled(false);

                cells[i][j] = cell;
                gridLayout.addView(cell);
            }
        }
    }

    private void onCellClick(View view) {
        if (!isMyTurn) return;

        int[] position = (int[]) view.getTag();
        int row = position[0];
        int col = position[1];

        String currentPlayer = gameSession.getCurrentPlayer();

        if (gameSession.makeMove(row, col, currentPlayer)) {
            updateCell(row, col, currentPlayer);

            MoveRequest move = new MoveRequest(1, currentPlayer, row, col);
            move.setBoardState(GameLogic.boardToString(gameSession.getBoard()));
            networkService.sendMove(move);

            String winner = gameSession.checkWinner();
            if (winner != null) {
                handleGameEnd(winner);
            } else {
                setMyTurn(false);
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

    private void setMyTurn(boolean myTurn) {
        isMyTurn = myTurn;

        runOnUiThread(() -> {
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    cells[i][j].setEnabled(myTurn && cells[i][j].getText().toString().isEmpty());
                }
            }

            if (myTurn) {
                tvCurrentPlayer.setText("À votre tour (" + gameSession.getCurrentPlayer() + ")");
            } else {
                tvCurrentPlayer.setText("Tour de l'adversaire...");
            }
        });
    }

    private void handleGameEnd(String winner) {
        disableAllCells();

        String message;
        switch (winner) {
            case "X":
                message = "Le joueur X a gagné !";
                gameSession.setScoreX(1);
                break;
            case "O":
                message = "Le joueur O a gagné !";
                gameSession.setScoreO(1);
                break;
            case "DRAW":
                message = "Match nul !";
                gameSession.setDraws(1);
                break;
            default:
                message = "Partie terminée";
        }

        updateUI();

        new AlertDialog.Builder(this)
                .setTitle("Partie terminée")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .show();
    }

    private void disableAllCells() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                cells[i][j].setEnabled(false);
            }
        }
    }

    private void updateUI() {
        tvScoreX.setText("X: " + gameSession.getScoreX());
        tvScoreO.setText("O: " + gameSession.getScoreO());
        tvDraws.setText("Nuls: " + gameSession.getDraws());
    }

    @Override
    public void onConnected() {
        runOnUiThread(() -> {
            Toast.makeText(this, "Connecté au jeu en ligne", Toast.LENGTH_SHORT).show();
            setMyTurn(true);
        });
    }

    @Override
    public void onDisconnected() {
        runOnUiThread(() -> {
            Toast.makeText(this, "Déconnecté du serveur", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    public void onMessageReceived(String message) {
        try {
            Object receivedObject = XMLParser.fromXML(message);

            if (receivedObject instanceof MoveRequest) {
                handleReceivedMove((MoveRequest) receivedObject);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleReceivedMove(MoveRequest move) {
        runOnUiThread(() -> {
            int row = move.getRow();
            int col = move.getCol();
            String symbol = move.getPlayerSymbol();

            gameSession.makeMove(row, col, symbol);
            updateCell(row, col, symbol);

            String winner = gameSession.checkWinner();
            if (winner != null) {
                handleGameEnd(winner);
            } else {
                setMyTurn(true);
                updateCurrentPlayer();
            }
        });
    }

    @Override
    public void onError(String error) {
        runOnUiThread(() -> {
            Toast.makeText(this, "Erreur: " + error, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkService != null) {
            networkService.disconnect();
        }
    }
}