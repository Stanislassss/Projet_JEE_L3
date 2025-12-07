-- ============================================
-- Script d'insertion des données de test pour les entraînements
-- Projet: Football Management System
-- Version: 1.0
-- Description: Insère 10 entraînements de test sur 2 semaines
-- ============================================

-- Nettoyage (si besoin de réinitialiser)
DELETE FROM training_attendance;
DELETE FROM trainings;

-- ============================================
-- ENTRAÎNEMENTS DE LA SEMAINE DERNIÈRE (5)
-- ============================================

-- Entraînement 1: Physique (semaine dernière)
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-15 10:00:00', 'Terrain principal', 90, 'PHYSICAL', 'Travail cardio et endurance. Circuit training avec 5 ateliers de 10 minutes.', datetime('now'), datetime('now'));

-- Entraînement 2: Technique (semaine dernière)
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-16 15:30:00', 'Terrain synthétique', 75, 'TECHNICAL', 'Contrôle de balle et passes courtes. Exercices de précision.', datetime('now'), datetime('now'));

-- Entraînement 3: Tactique (semaine dernière)
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-17 16:00:00', 'Terrain principal', 120, 'TACTICAL', 'Schéma 4-3-3. Travail sur les transitions défense-attaque.', datetime('now'), datetime('now'));

-- Entraînement 4: Match d'entraînement (semaine dernière)
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-18 14:00:00', 'Terrain principal', 90, 'MATCH_PRACTICE', 'Opposition 11 vs 11. Focus sur l'application des consignes tactiques.', datetime('now'), datetime('now'));

-- Entraînement 5: Récupération (semaine dernière)
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-19 11:00:00', 'Salle de musculation', 60, 'RECOVERY', 'Étirements, yoga et bain froid. Récupération active après le match.', datetime('now'), datetime('now'));

-- ============================================
-- ENTRAÎNEMENTS DE CETTE SEMAINE (5)
-- ============================================

-- Entraînement 6: Physique
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-22 10:00:00', 'Terrain principal', 90, 'PHYSICAL', 'Travail explosivité et vitesse. Sprints courts et sauts.', datetime('now'), datetime('now'));

-- Entraînement 7: Technique
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-23 15:30:00', 'Terrain synthétique', 80, 'TECHNICAL', 'Frappes au but et centres. Travail avec les attaquants et ailiers.', datetime('now'), datetime('now'));

-- Entraînement 8: Tactique
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-24 16:00:00', 'Terrain principal', 120, 'TACTICAL', 'Préparation match du weekend. Analyse vidéo de l''adversaire.', datetime('now'), datetime('now'));

-- Entraînement 9: Match d'entraînement
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-25 14:00:00', 'Terrain principal', 90, 'MATCH_PRACTICE', 'Répétition générale avant le match. Mise en situation réelle.', datetime('now'), datetime('now'));

-- Entraînement 10: Récupération
INSERT INTO trainings (date, location, duration, type, notes, created_at, updated_at) VALUES
('2024-01-26 11:00:00', 'Piscine municipale', 45, 'RECOVERY', 'Natation et aquagym pour la récupération musculaire.', datetime('now'), datetime('now'));

-- ============================================
-- PRÉSENCES AUX ENTRAÎNEMENTS
-- (Lier les joueurs aux entraînements)
-- ============================================

-- Entraînement 1: 15 joueurs présents
INSERT INTO training_attendance (training_id, player_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), 
(1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15);

-- Entraînement 2: 18 joueurs présents
INSERT INTO training_attendance (training_id, player_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6), (2, 7), (2, 8), 
(2, 9), (2, 10), (2, 11), (2, 12), (2, 13), (2, 14), (2, 15),
(2, 16), (2, 17), (2, 18);

-- Entraînement 3: 20 joueurs présents (complet)
INSERT INTO training_attendance (training_id, player_id) VALUES
(3, 1), (3, 2), (3, 3), (3, 4), (3, 5), (3, 6), (3, 7), (3, 8), 
(3, 9), (3, 10), (3, 11), (3, 12), (3, 13), (3, 14), (3, 15),
(3, 16), (3, 17), (3, 18), (3, 19), (3, 20);

-- Entraînement 4: 19 joueurs présents
INSERT INTO training_attendance (training_id, player_id) VALUES
(4, 1), (4, 2), (4, 3), (4, 4), (4, 5), (4, 6), (4, 7), (4, 8), 
(4, 9), (4, 10), (4, 11), (4, 12), (4, 13), (4, 14), (4, 15),
(4, 16), (4, 17), (4, 18), (4, 19);

-- Entraînement 5: 12 joueurs présents (récupération, facultatif)
INSERT INTO training_attendance (training_id, player_id) VALUES
(5, 1), (5, 4), (5, 5), (5, 7), (5, 8), (5, 10), (5, 12), (5, 13),
(5, 15), (5, 16), (5, 18), (5, 20);

-- Entraînements futurs: pas de présences enregistrées encore
-- (Les entraînements 6-10 n'ont pas encore eu lieu)

-- ============================================
-- VÉRIFICATIONS
-- ============================================

-- Afficher tous les entraînements
SELECT 
    id, 
    date, 
    location, 
    duration, 
    type, 
    notes 
FROM trainings 
ORDER BY date DESC;

-- Afficher le nombre de présents par entraînement
SELECT 
    t.id,
    t.date,
    t.type,
    t.location,
    COUNT(ta.player_id) as nb_presents
FROM trainings t
LEFT JOIN training_attendance ta ON t.id = ta.training_id
GROUP BY t.id
ORDER BY t.date DESC;

-- Afficher les entraînements à venir
SELECT 
    id, 
    date, 
    location, 
    type 
FROM trainings 
WHERE date >= datetime('now')
ORDER BY date ASC;

-- Message de confirmation
SELECT '✓ 10 entraînements de test insérés avec succès!' as status;
SELECT '✓ Présences enregistrées pour les 5 premiers entraînements' as status;
