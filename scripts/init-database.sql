-- ============================================
-- Script d'initialisation de la base de données
-- Football Management System
-- ============================================

-- NOTE : Ce script est optionnel car Hibernate génère
-- automatiquement les tables avec la configuration hbm2ddl.auto=update
-- Il sert de référence pour la structure de la base

-- ============================================
-- Activation des contraintes de clés étrangères
-- ============================================
PRAGMA foreign_keys = ON;

-- ============================================
-- Table des utilisateurs (authentification)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'COACH', 'PLAYER')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- ============================================
-- Table des joueurs
-- ============================================
CREATE TABLE IF NOT EXISTS players (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    date_of_birth DATE NOT NULL,
    position VARCHAR(30) NOT NULL,
    jersey_number INTEGER UNIQUE,
    photo_url VARCHAR(255),
    phone VARCHAR(20),
    email VARCHAR(100),
    height DECIMAL(5,2),
    weight DECIMAL(5,2),
    nationality VARCHAR(50),
    is_active BOOLEAN DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- Table du staff
-- ============================================
CREATE TABLE IF NOT EXISTS staff (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('COACH', 'ASSISTANT_COACH', 'PHYSIO', 'DOCTOR', 'MANAGER')),
    phone VARCHAR(20),
    email VARCHAR(100),
    hire_date DATE,
    is_active BOOLEAN DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_players_last_name ON players(last_name);
CREATE INDEX IF NOT EXISTS idx_staff_role ON staff(role);
