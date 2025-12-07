package com.football.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour le classement des meilleurs buteurs
 * 
 * <p>Contient la liste des top buteurs avec leurs statistiques</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 6
 */
public class TopScorersDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Liste des buteurs (top 5)
     */
    private List<ScorerDTO> scorers;
    
    // Constructeurs
    
    public TopScorersDTO() {
        this.scorers = new ArrayList<>();
    }
    
    public TopScorersDTO(List<ScorerDTO> scorers) {
        this.scorers = scorers != null ? scorers : new ArrayList<>();
    }
    
    // Getters et Setters
    
    public List<ScorerDTO> getScorers() {
        return scorers;
    }
    
    public void setScorers(List<ScorerDTO> scorers) {
        this.scorers = scorers;
    }
    
    /**
     * DTO interne pour les informations d'un buteur
     */
    public static class ScorerDTO implements Serializable {
        
        private static final long serialVersionUID = 1L;
        
        /**
         * ID du joueur
         */
        private Long playerId;
        
        /**
         * Nom complet du joueur
         */
        private String playerName;
        
        /**
         * Numéro de maillot
         */
        private Integer jerseyNumber;
        
        /**
         * Nombre total de buts marqués
         */
        private long goalsCount;
        
        // Constructeurs
        
        public ScorerDTO() {
        }
        
        public ScorerDTO(Long playerId, String playerName, Integer jerseyNumber, long goalsCount) {
            this.playerId = playerId;
            this.playerName = playerName;
            this.jerseyNumber = jerseyNumber;
            this.goalsCount = goalsCount;
        }
        
        // Getters et Setters
        
        public Long getPlayerId() {
            return playerId;
        }
        
        public void setPlayerId(Long playerId) {
            this.playerId = playerId;
        }
        
        public String getPlayerName() {
            return playerName;
        }
        
        public void setPlayerName(String playerName) {
            this.playerName = playerName;
        }
        
        public Integer getJerseyNumber() {
            return jerseyNumber;
        }
        
        public void setJerseyNumber(Integer jerseyNumber) {
            this.jerseyNumber = jerseyNumber;
        }
        
        public long getGoalsCount() {
            return goalsCount;
        }
        
        public void setGoalsCount(long goalsCount) {
            this.goalsCount = goalsCount;
        }
    }
}
