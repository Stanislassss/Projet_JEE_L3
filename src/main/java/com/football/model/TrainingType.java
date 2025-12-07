package com.football.model;

/**
 * Énumération représentant les différents types d'entraînement.
 * 
 * <p>Catégorise les entraînements selon leur objectif principal.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01-01
 */
public enum TrainingType {
    
    /**
     * Entraînement physique (cardio, renforcement musculaire, endurance).
     */
    PHYSICAL("Physique"),
    
    /**
     * Entraînement technique (contrôle de balle, passes, tirs, dribbles).
     */
    TECHNICAL("Technique"),
    
    /**
     * Entraînement tactique (schémas de jeu, positionnement, stratégies).
     */
    TACTICAL("Tactique"),
    
    /**
     * Séance de récupération (étirements, massage, yoga, natation).
     */
    RECOVERY("Récupération"),
    
    /**
     * Match d'entraînement ou opposition.
     */
    MATCH_PRACTICE("Match d'entraînement");

    private final String displayName;

    /**
     * Constructeur de l'énumération.
     * 
     * @param displayName Nom d'affichage de ce type d'entraînement
     */
    TrainingType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Retourne le nom d'affichage du type d'entraînement.
     * 
     * @return Le nom d'affichage
     */
    public String getDisplayName() {
        return displayName;
    }
}
