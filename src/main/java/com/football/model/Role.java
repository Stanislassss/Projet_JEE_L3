package com.football.model;

/**
 * Énumération des rôles utilisateurs dans l'application.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
public enum Role {
    /**
     * Administrateur avec tous les privilèges
     */
    ADMIN,
    
    /**
     * Entraîneur avec privilèges de gestion d'équipe
     */
    COACH,
    
    /**
     * Joueur avec accès limité en lecture
     */
    PLAYER
}
