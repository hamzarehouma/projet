package com.example.xogame.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.xogame.R;
import com.example.xogame.network.NetworkGameService;

public class MultiplayerMenuActivity extends AppCompatActivity
        implements NetworkGameService.NetworkCallback {

    private EditText etServerIp, etServerPort;
    private Button btnConnect, btnLocalGame, btnOnlineGame;
    private TextView tvConnectionStatus;

    private NetworkGameService networkService;
    private boolean isConnected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multiplayer_menu);

        initializeViews();
        setupListeners();
    }

    private void initializeViews() {
        etServerIp = findViewById(R.id.etServerIp);
        etServerPort = findViewById(R.id.etServerPort);
        btnConnect = findViewById(R.id.btnConnect);
        btnLocalGame = findViewById(R.id.btnLocalGame);
        btnOnlineGame = findViewById(R.id.btnOnlineGame);
        tvConnectionStatus = findViewById(R.id.tvConnectionStatus);
    }

    private void setupListeners() {
        btnConnect.setOnClickListener(v -> toggleConnection());

        btnLocalGame.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("playerSymbol", "X");
            intent.putExtra("gameCount", 5);
            intent.putExtra("isOnline", false);
            startActivity(intent);
        });

        btnOnlineGame.setOnClickListener(v -> {
            if (isConnected) {
                Intent intent = new Intent(this, MultiplayerGameActivity.class);
                intent.putExtra("serverIp", etServerIp.getText().toString());
                intent.putExtra("serverPort", Integer.parseInt(etServerPort.getText().toString()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Veuillez d'abord vous connecter au serveur", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleConnection() {
        if (isConnected) {
            disconnectFromServer();
        } else {
            connectToServer();
        }
    }

    private void connectToServer() {
        String ip = etServerIp.getText().toString();
        String portStr = etServerPort.getText().toString();

        if (ip.isEmpty() || portStr.isEmpty()) {
            Toast.makeText(this, "Veuillez saisir l'IP et le port du serveur", Toast.LENGTH_SHORT).show();
            return;
        }

        int port = Integer.parseInt(portStr);
        networkService = new NetworkGameService(ip, port, this);
        networkService.connect();

        btnConnect.setEnabled(false);
        btnConnect.setText("Connexion...");
    }

    private void disconnectFromServer() {
        if (networkService != null) {
            networkService.disconnect();
        }
    }

    @Override
    public void onConnected() {
        runOnUiThread(() -> {
            isConnected = true;
            btnConnect.setText("Déconnecter");
            btnConnect.setEnabled(true);
            tvConnectionStatus.setText("Connecté");
            tvConnectionStatus.setTextColor(getResources().getColor(R.color.x_color));
            btnOnlineGame.setEnabled(true);
            Toast.makeText(this, "Connecté au serveur", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onDisconnected() {
        runOnUiThread(() -> {
            isConnected = false;
            btnConnect.setText("Connecter");
            tvConnectionStatus.setText("Déconnecté");
            tvConnectionStatus.setTextColor(getResources().getColor(R.color.o_color));
            btnOnlineGame.setEnabled(false);
            Toast.makeText(this, "Déconnecté du serveur", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onMessageReceived(String message) {
        runOnUiThread(() -> {
            Toast.makeText(this, "Message: " + message, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onError(String error) {
        runOnUiThread(() -> {
            btnConnect.setEnabled(true);
            btnConnect.setText("Connecter");
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkService != null && isConnected) {
            networkService.disconnect();
        }
    }
}