package com.server.xogame;

import com.server.xogame.service.GameService;
import com.server.xogame.model.MoveRequest;
import com.server.xogame.model.GameResponse;
import com.server.xogame.util.XMLUtil;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClientHandler implements Runnable {
    private static final Logger logger = LogManager.getLogger(ClientHandler.class);

    private Socket clientSocket;
    private GameService gameService;
    private BufferedReader input;
    private PrintWriter output;

    public ClientHandler(Socket socket, GameService gameService) {
        this.clientSocket = socket;
        this.gameService = gameService;
    }

    @Override
    public void run() {
        try {
            input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            output = new PrintWriter(clientSocket.getOutputStream(), true);

            String clientMessage;
            while ((clientMessage = input.readLine()) != null) {
                logger.info("Message reçu: " + clientMessage);
                String response = processMessage(clientMessage);
                output.println(response);
            }
        } catch (Exception e) {
            logger.error("Erreur avec le client: " + e.getMessage());
        } finally {
            closeConnection();
        }
    }

    private String processMessage(String message) {
        try {
            if (message.startsWith("<MoveRequest>")) {
                MoveRequest moveRequest = XMLUtil.parseMoveRequest(message);
                GameResponse response = gameService.processMove(moveRequest);
                return XMLUtil.toXML(response);
            } else if (message.startsWith("<NewGame>")) {
                GameResponse response = gameService.startNewGame();
                return XMLUtil.toXML(response);
            } else if (message.startsWith("<GetGameState>")) {
                int gameId = extractGameId(message);
                GameResponse response = gameService.getGameState(gameId);
                return XMLUtil.toXML(response);
            } else {
                return "<Error>Commande non reconnue</Error>";
            }
        } catch (Exception e) {
            logger.error("Erreur traitement message: " + e.getMessage());
            return "<Error>" + e.getMessage() + "</Error>";
        }
    }

    private int extractGameId(String message) {
        // Implémentation simple pour extraire l'ID du jeu
        return Integer.parseInt(message.replace("<GetGameState>", "").replace("</GetGameState>", ""));
    }

    private void closeConnection() {
        try {
            if (input != null) input.close();
            if (output != null) output.close();
            if (clientSocket != null) clientSocket.close();
        } catch (Exception e) {
            logger.error("Erreur fermeture connexion: " + e.getMessage());
        }
    }
}