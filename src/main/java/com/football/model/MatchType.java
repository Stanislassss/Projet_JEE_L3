package com.football.model;

/**
 * Enumération représentant le type de match.
 * 
 * <p>Indique si le match se joue à domicile ou à l'extérieur.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
public enum MatchType {
    
    /**
     * Match à domicile.
     */
    HOME("Domicile"),
    
    /**
     * Match à l'extérieur.
     */
    AWAY("Extérieur");

    private final String displayName;

    /**
     * Constructeur de l'énumération.
     * 
     * @param displayName nom d'affichage du type
     */
    MatchType(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Retourne le nom d'affichage du type de match.
     * 
     * @return le nom d'affichage
     */
    public String getDisplayName() {
        return displayName;
    }
}
