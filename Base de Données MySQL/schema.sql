-- Création de la base de données
CREATE DATABASE IF NOT EXISTS xo_game_dbases;
USE xo_game_dbases;

-- Table des tournois
CREATE TABLE tournaments (
    id INT PRIMARY KEY AUTO_INCREMENT,
    start_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_games INT NOT NULL,
    player_x_wins INT DEFAULT 0,
    player_o_wins INT DEFAULT 0,
    draws INT DEFAULT 0,
    winner VARCHAR(10),
    status ENUM('ongoing', 'completed') DEFAULT 'ongoing'
);

-- Table des parties
CREATE TABLE games (
    id INT PRIMARY KEY AUTO_INCREMENT,
    tournament_id INT,
    game_number INT NOT NULL,
    board_state VARCHAR(9) DEFAULT '         ',
    current_player ENUM('X', 'O') DEFAULT 'X',
    winner VARCHAR(10),
    status ENUM('ongoing', 'completed') DEFAULT 'ongoing',
    start_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    end_time DATETIME,
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id) ON DELETE CASCADE
);

-- Table des mouvements
CREATE TABLE moves (
    id INT PRIMARY KEY AUTO_INCREMENT,
    game_id INT,
    player VARCHAR(1) NOT NULL,
    position INT NOT NULL,
    move_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE
);

-- Index pour optimiser les performances
CREATE INDEX idx_tournaments_status ON tournaments(status);
CREATE INDEX idx_games_tournament_id ON games(tournament_id);
CREATE INDEX idx_games_status ON games(status);
CREATE INDEX idx_moves_game_id ON moves(game_id);