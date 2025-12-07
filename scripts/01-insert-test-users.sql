-- ============================================================
-- Script d'insertion des utilisateurs de test
-- Base de données: football_management.db (SQLite)
-- ============================================================
-- 
-- Ce script insère 3 utilisateurs de test avec des mots de passe hashés BCrypt.
-- Mot de passe pour tous les comptes: Password123
-- 
-- IMPORTANT: Les mots de passe sont déjà hashés avec BCrypt (coût=12)
-- Ne pas modifier les hash ci-dessous!
-- ============================================================

-- Insertion des utilisateurs de test
-- Tous les utilisateurs ont le mot de passe: Password123

-- 1. Administrateur
INSERT INTO users (id, username, password, email, first_name, last_name, role, active, created_at)
VALUES (
    1,
    'admin',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIpSVuK3qK',
    'admin@football.com',
    'Admin',
    'System',
    'ADMIN',
    1,
    datetime('now')
);

-- 2. Entraîneur
INSERT INTO users (id, username, password, email, first_name, last_name, role, active, created_at)
VALUES (
    2,
    'coach',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIpSVuK3qK',
    'coach@football.com',
    'Jean',
    'Dupont',
    'COACH',
    1,
    datetime('now')
);

-- 3. Joueur
INSERT INTO users (id, username, password, email, first_name, last_name, role, active, created_at)
VALUES (
    3,
    'player',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIpSVuK3qK',
    'player@football.com',
    'Marc',
    'Martin',
    'PLAYER',
    1,
    datetime('now')
);

-- Vérification des insertions
SELECT id, username, email, role, active FROM users;

-- ============================================================
-- FIN DU SCRIPT
-- ============================================================
