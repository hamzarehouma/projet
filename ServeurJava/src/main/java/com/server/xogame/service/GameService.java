package com.server.xogame.service;

import com.server.xogame.model.GameSession;
import com.server.xogame.model.MoveRequest;
import com.server.xogame.model.GameResponse;
import com.server.xogame.util.GameValidator;

public class GameService {
    private DatabaseService databaseService;

    public GameService(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    public GameResponse processMove(MoveRequest moveRequest) {
        try {
            // Récupérer la session de jeu
            GameSession game = databaseService.getGameSession(moveRequest.getGameId());
            if (game == null) {
                return new GameResponse(false, "Jeu non trouvé");
            }

            // Vérifier si c'est le tour du joueur
            if (!game.getCurrentPlayer().equals(moveRequest.getPlayer())) {
                return new GameResponse(false, "Ce n'est pas votre tour");
            }

            // Vérifier si la position est valide
            char[] board = game.getBoardState().toCharArray();
            if (board[moveRequest.getPosition()] != ' ') {
                return new GameResponse(false, "Position déjà occupée");
            }

            // Effectuer le mouvement
            board[moveRequest.getPosition()] = moveRequest.getPlayer().charAt(0);
            game.setBoardState(new String(board));

            // Vérifier s'il y a un gagnant
            String winner = GameValidator.checkWinner(game.getBoardState());
            if (winner != null) {
                game.setWinner(winner);
                game.setStatus("completed");
                game.setCurrentPlayer(null);

                // Mettre à jour le tournoi
                databaseService.updateTournamentStats(game.getTournamentId(), winner);
            } else if (GameValidator.isBoardFull(game.getBoardState())) {
                // Match nul
                game.setWinner("Draw");
                game.setStatus("completed");
                game.setCurrentPlayer(null);

                // Mettre à jour le tournoi
                databaseService.updateTournamentStats(game.getTournamentId(), "Draw");
            } else {
                // Changer de joueur
                game.setCurrentPlayer(game.getCurrentPlayer().equals("X") ? "O" : "X");
            }

            // Sauvegarder le mouvement et mettre à jour le jeu
            databaseService.saveMove(moveRequest);
            databaseService.updateGameSession(game);

            GameResponse response = new GameResponse(true, "Mouvement effectué");
            response.setBoardState(game.getBoardState());
            response.setCurrentPlayer(game.getCurrentPlayer());
            response.setWinner(game.getWinner());
            response.setGameStatus(game.getStatus());
            response.setGameId(game.getId());

            return response;
        } catch (Exception e) {
            return new GameResponse(false, "Erreur: " + e.getMessage());
        }
    }

    public GameResponse startNewGame() {
        try {
            // Créer un nouveau tournoi ou utiliser un existant
            int tournamentId = databaseService.createNewTournament(5); // 5 parties par défaut
            GameSession newGame = databaseService.createNewGame(tournamentId, 1);

            GameResponse response = new GameResponse(true, "Nouvelle partie créée");
            response.setGameId(newGame.getId());
            response.setBoardState(newGame.getBoardState());
            response.setCurrentPlayer(newGame.getCurrentPlayer());

            return response;
        } catch (Exception e) {
            return new GameResponse(false, "Erreur création jeu: " + e.getMessage());
        }
    }

    public GameResponse getGameState(int gameId) {
        try {
            GameSession game = databaseService.getGameSession(gameId);
            if (game == null) {
                return new GameResponse(false, "Jeu non trouvé");
            }

            GameResponse response = new GameResponse(true, "État du jeu récupéré");
            response.setBoardState(game.getBoardState());
            response.setCurrentPlayer(game.getCurrentPlayer());
            response.setWinner(game.getWinner());
            response.setGameStatus(game.getStatus());
            response.setGameId(game.getId());

            return response;
        } catch (Exception e) {
            return new GameResponse(false, "Erreur récupération état: " + e.getMessage());
        }
    }
}