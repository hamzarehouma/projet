USE xo_game_dbases;

-- Insertion d'un tournoi exemple
INSERT INTO tournaments (total_games, player_x_wins, player_o_wins, draws, winner, status) 
VALUES (5, 2, 2, 1, 'Draw', 'completed');

-- Insertion de parties exemple
INSERT INTO games (tournament_id, game_number, board_state, winner, status) 
VALUES 
(1, 1, 'XOXOXOXOX', 'Draw', 'completed'),
(1, 2, 'X  O X  O', 'X', 'completed'),
(1, 3, '  X O X  ', 'O', 'completed'),
(1, 4, 'XOX   XO ', 'X', 'completed'),
(1, 5, 'O X O X X', 'Draw', 'completed');