package com.server.xogame;

import com.server.xogame.service.GameService;
import com.server.xogame.service.DatabaseService;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameServer {
    private static final Logger logger = LogManager.getLogger(GameServer.class);
    private static final int PORT = 8080;
    private static final int THREAD_POOL_SIZE = 10;

    private ServerSocket serverSocket;
    private ExecutorService threadPool;
    private GameService gameService;
    private DatabaseService databaseService;
    private boolean isRunning;

    public GameServer() {
        this.threadPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        this.databaseService = new DatabaseService();
        this.gameService = new GameService(databaseService);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            isRunning = true;
            logger.info("Serveur XO Game démarré sur le port " + PORT);

            while (isRunning) {
                Socket clientSocket = serverSocket.accept();
                logger.info("Nouveau client connecté: " + clientSocket.getInetAddress());

                ClientHandler clientHandler = new ClientHandler(clientSocket, gameService);
                threadPool.execute(clientHandler);
            }
        } catch (Exception e) {
            logger.error("Erreur du serveur: " + e.getMessage());
        } finally {
            stop();
        }
    }

    public void stop() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            threadPool.shutdown();
            databaseService.close();
            logger.info("Serveur arrêté");
        } catch (Exception e) {
            logger.error("Erreur lors de l'arrêt: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        GameServer server = new GameServer();
        server.start();
    }
}