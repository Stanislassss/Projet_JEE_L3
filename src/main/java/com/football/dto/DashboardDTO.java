package com.football.dto;

import java.io.Serializable;

/**
 * DTO pour les données du tableau de bord principal
 * 
 * <p>Agrège toutes les informations importantes pour la vue d'ensemble :
 * <ul>
 *   <li>Prochain match planifié</li>
 *   <li>Prochain entraînement</li>
 *   <li>Statistiques de l'équipe (joueurs, matchs)</li>
 *   <li>Top buteurs de la saison</li>
 * </ul>
 * </p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 6
 */
public class DashboardDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Prochain match planifié (null si aucun)
     */
    private MatchDTO nextMatch;
    
    /**
     * Prochain entraînement planifié (null si aucun)
     */
    private TrainingDTO nextTraining;
    
    /**
     * Statistiques générales de l'équipe
     */
    private TeamStatisticsDTO teamStatistics;
    
    /**
     * Top 5 des buteurs de la saison
     */
    private TopScorersDTO topScorers;
    
    // Constructeurs
    
    public DashboardDTO() {
    }
    
    public DashboardDTO(MatchDTO nextMatch, TrainingDTO nextTraining, 
                       TeamStatisticsDTO teamStatistics, TopScorersDTO topScorers) {
        this.nextMatch = nextMatch;
        this.nextTraining = nextTraining;
        this.teamStatistics = teamStatistics;
        this.topScorers = topScorers;
    }
    
    // Getters et Setters
    
    public MatchDTO getNextMatch() {
        return nextMatch;
    }
    
    public void setNextMatch(MatchDTO nextMatch) {
        this.nextMatch = nextMatch;
    }
    
    public TrainingDTO getNextTraining() {
        return nextTraining;
    }
    
    public void setNextTraining(TrainingDTO nextTraining) {
        this.nextTraining = nextTraining;
    }
    
    public TeamStatisticsDTO getTeamStatistics() {
        return teamStatistics;
    }
    
    public void setTeamStatistics(TeamStatisticsDTO teamStatistics) {
        this.teamStatistics = teamStatistics;
    }
    
    public TopScorersDTO getTopScorers() {
        return topScorers;
    }
    
    public void setTopScorers(TopScorersDTO topScorers) {
        this.topScorers = topScorers;
    }
}
