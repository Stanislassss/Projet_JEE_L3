-- ============================================================================
-- Script d'insertion de matchs de test
-- ============================================================================
-- Description : Insère 15 matchs (5 passés avec résultats, 10 à venir)
-- Author      : Football Management System
-- Version     : 1.0
-- Phase       : 5
-- ============================================================================

-- Matchs passés avec résultats
INSERT INTO matches (id, opponent, match_date, location, match_type, competition, notes, goals_for, goals_against, created_at, updated_at)
VALUES 
(1, 'FC Lions', '2024-01-15 15:00:00', 'Stade Municipal', 'HOME', 'Championnat Regional', 'Victoire écrasante', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'AS Tigers', '2024-01-22 14:30:00', 'Stade des Tigers', 'AWAY', 'Championnat Regional', 'Match serré', 2, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Racing Club', '2024-02-05 16:00:00', 'Stade Municipal', 'HOME', 'Coupe Régionale', 'Défaite malheureuse', 1, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Sporting United', '2024-02-12 15:00:00', 'Complexe Sportif', 'AWAY', 'Championnat Regional', 'Belle victoire à l extérieur', 3, 0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Olympic FC', '2024-02-19 17:00:00', 'Stade Municipal', 'HOME', 'Championnat Regional', 'Match nul frustrant', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Buteurs pour le match 1 (4-1)
INSERT INTO match_scorers (match_id, player_id) VALUES (1, 14); -- Mohamed Hassan (2 buts)
INSERT INTO match_scorers (match_id, player_id) VALUES (1, 14);
INSERT INTO match_scorers (match_id, player_id) VALUES (1, 15); -- Kevin Dubois
INSERT INTO match_scorers (match_id, player_id) VALUES (1, 16); -- Youssef Benali

-- Buteurs pour le match 2 (2-2)
INSERT INTO match_scorers (match_id, player_id) VALUES (2, 14); -- Mohamed Hassan
INSERT INTO match_scorers (match_id, player_id) VALUES (2, 17); -- Antoine Lefevre

-- Buteurs pour le match 3 (1-2)
INSERT INTO match_scorers (match_id, player_id) VALUES (3, 15); -- Kevin Dubois

-- Buteurs pour le match 4 (3-0)
INSERT INTO match_scorers (match_id, player_id) VALUES (4, 14); -- Mohamed Hassan
INSERT INTO match_scorers (match_id, player_id) VALUES (4, 16); -- Youssef Benali
INSERT INTO match_scorers (match_id, player_id) VALUES (4, 15); -- Kevin Dubois

-- Buteurs pour le match 5 (1-1)
INSERT INTO match_scorers (match_id, player_id) VALUES (5, 17); -- Antoine Lefevre

-- Composition du match 1
INSERT INTO match_starters (match_id, player_id) VALUES (1, 1), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 11), (1, 13), (1, 14), (1, 15);
INSERT INTO match_substitutes (match_id, player_id) VALUES (1, 2), (1, 3), (1, 10), (1, 12), (1, 16), (1, 17);

-- Composition du match 2
INSERT INTO match_starters (match_id, player_id) VALUES (2, 1), (2, 4), (2, 5), (2, 6), (2, 7), (2, 8), (2, 9), (2, 11), (2, 13), (2, 14), (2, 16);
INSERT INTO match_substitutes (match_id, player_id) VALUES (2, 2), (2, 3), (2, 10), (2, 12), (2, 15), (2, 17);

-- Matchs à venir
INSERT INTO matches (id, opponent, match_date, location, match_type, competition, notes, created_at, updated_at)
VALUES 
(6, 'FC Dynamo', '2025-02-01 15:00:00', 'Stade Municipal', 'HOME', 'Championnat Regional', 'Match important pour le classement', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'AS Victoire', '2025-02-08 14:30:00', 'Stade Victoire', 'AWAY', 'Championnat Regional', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'FC Etoiles', '2025-02-15 16:00:00', 'Stade Municipal', 'HOME', 'Coupe Régionale', 'Quart de finale', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'Racing Sport', '2025-02-22 15:00:00', 'Complexe Racing', 'AWAY', 'Championnat Regional', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'Athletic Club', '2025-03-01 17:00:00', 'Stade Municipal', 'HOME', 'Championnat Regional', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'Union Sportive', '2025-03-08 15:30:00', 'Stade Union', 'AWAY', 'Championnat Regional', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 'FC Amicale', '2025-03-15 16:00:00', 'Stade Municipal', 'HOME', 'Championnat Regional', 'Derby local', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(13, 'Sporting Elite', '2025-03-22 14:00:00', 'Stade Elite', 'AWAY', 'Championnat Regional', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(14, 'FC Phoenix', '2025-03-29 15:00:00', 'Stade Municipal', 'HOME', 'Coupe Régionale', 'Demi-finale', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(15, 'AS Jeunesse', '2025-04-05 16:30:00', 'Complexe Jeunesse', 'AWAY', 'Championnat Regional', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Composition pour le prochain match (match 6)
INSERT INTO match_starters (match_id, player_id) VALUES (6, 1), (6, 4), (6, 5), (6, 6), (6, 7), (6, 8), (6, 9), (6, 11), (6, 13), (6, 14), (6, 15);
INSERT INTO match_substitutes (match_id, player_id) VALUES (6, 2), (6, 3), (6, 10), (6, 12), (6, 16), (6, 17), (6, 18);

-- ============================================================================
-- Fin du script
-- ============================================================================
