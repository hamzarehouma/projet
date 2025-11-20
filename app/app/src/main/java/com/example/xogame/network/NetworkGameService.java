package com.example.xogame.network;

import android.os.AsyncTask;
import android.util.Log;

import com.example.xogame.model.MoveRequest;
import com.example.xogame.model.GameResponse;

import java.io.*;
import java.net.Socket;

public class NetworkGameService {
    private static final String TAG = "NetworkGameService";
    private static final int TIMEOUT = 5000;

    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private String serverIp;
    private int serverPort;
    private NetworkCallback callback;
    private boolean connected = false;

    public interface NetworkCallback {
        void onConnected();
        void onDisconnected();
        void onMessageReceived(String message);
        void onError(String error);
    }

    public NetworkGameService(String serverIp, int serverPort, NetworkCallback callback) {
        this.serverIp = serverIp;
        this.serverPort = serverPort;
        this.callback = callback;
    }

    public void connect() {
        new ConnectTask().execute();
    }

    public void disconnect() {
        new DisconnectTask().execute();
    }

    public void sendMove(MoveRequest move) {
        new SendMoveTask().execute(move);
    }

    private class ConnectTask extends AsyncTask<Void, Void, Boolean> {
        private String errorMessage;

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                socket = new Socket(serverIp, serverPort);
                socket.setSoTimeout(TIMEOUT);

                reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                writer = new PrintWriter(socket.getOutputStream(), true);

                connected = true;
                return true;
            } catch (IOException e) {
                errorMessage = e.getMessage();
                Log.e(TAG, "Connection failed: " + errorMessage);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                callback.onConnected();
                startListening();
            } else {
                callback.onError("Erreur connexion: " + errorMessage);
            }
        }
    }

    private class DisconnectTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            connected = false;
            try {
                if (writer != null) writer.close();
                if (reader != null) reader.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                Log.e(TAG, "Error during disconnect", e);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            callback.onDisconnected();
        }
    }

    private class SendMoveTask extends AsyncTask<MoveRequest, Void, Boolean> {
        private String errorMessage;

        @Override
        protected Boolean doInBackground(MoveRequest... moves) {
            if (writer == null) return false;

            try {
                String xmlMessage = XMLParser.toXML(moves[0]);
                writer.println(xmlMessage);
                Log.d(TAG, "Move sent: " + xmlMessage);
                return true;
            } catch (Exception e) {
                errorMessage = e.getMessage();
                Log.e(TAG, "Error sending move", e);
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (!success) {
                callback.onError("Erreur envoi: " + errorMessage);
            }
        }
    }

    private void startListening() {
        new Thread(() -> {
            try {
                String message;
                while (connected && (message = reader.readLine()) != null) {
                    Log.d(TAG, "Message received: " + message);
                    final String finalMessage = message;
                    android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
                    mainHandler.post(() -> callback.onMessageReceived(finalMessage));
                }
            } catch (IOException e) {
                if (connected) {
                    Log.e(TAG, "Error reading from server", e);
                    android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
                    mainHandler.post(() -> callback.onError("Erreur réception: " + e.getMessage()));
                }
            }
        }).start();
    }

    public boolean isConnected() {
        return connected && socket != null && socket.isConnected() && !socket.isClosed();
    }
}