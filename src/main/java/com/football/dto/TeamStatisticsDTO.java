package com.football.dto;

import java.io.Serializable;

/**
 * DTO pour les statistiques générales de l'équipe
 * 
 * <p>Contient les métriques clés de performance de l'équipe :</p>
 * <ul>
 *   <li>Nombre total de joueurs</li>
 *   <li>Bilan des matchs (Victoires/Nuls/Défaites)</li>
 *   <li>Buts marqués et encaissés</li>
 *   <li>Taux de présence aux entraînements</li>
 * </ul>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 6
 */
public class TeamStatisticsDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Nombre total de joueurs actifs
     */
    private long totalPlayers;
    
    /**
     * Nombre total de matchs joués
     */
    private long totalMatches;
    
    /**
     * Nombre de victoires
     */
    private long wins;
    
    /**
     * Nombre de matchs nuls
     */
    private long draws;
    
    /**
     * Nombre de défaites
     */
    private long losses;
    
    /**
     * Total de buts marqués
     */
    private int goalsScored;
    
    /**
     * Total de buts encaissés
     */
    private int goalsConceded;
    
    /**
     * Taux de présence moyen aux entraînements (en pourcentage)
     */
    private double trainingAttendanceRate;
    
    // Constructeurs
    
    public TeamStatisticsDTO() {
    }
    
    public TeamStatisticsDTO(long totalPlayers, long totalMatches, long wins, 
                            long draws, long losses, int goalsScored, 
                            int goalsConceded, double trainingAttendanceRate) {
        this.totalPlayers = totalPlayers;
        this.totalMatches = totalMatches;
        this.wins = wins;
        this.draws = draws;
        this.losses = losses;
        this.goalsScored = goalsScored;
        this.goalsConceded = goalsConceded;
        this.trainingAttendanceRate = trainingAttendanceRate;
    }
    
    // Méthodes utilitaires
    
    /**
     * Calcule le pourcentage de victoires
     * @return Pourcentage de victoires (0-100)
     */
    public double getWinRate() {
        if (totalMatches == 0) return 0.0;
        return (wins * 100.0) / totalMatches;
    }
    
    /**
     * Calcule la différence de buts
     * @return Différence entre buts marqués et encaissés
     */
    public int getGoalDifference() {
        return goalsScored - goalsConceded;
    }
    
    // Getters et Setters
    
    public long getTotalPlayers() {
        return totalPlayers;
    }
    
    public void setTotalPlayers(long totalPlayers) {
        this.totalPlayers = totalPlayers;
    }
    
    public long getTotalMatches() {
        return totalMatches;
    }
    
    public void setTotalMatches(long totalMatches) {
        this.totalMatches = totalMatches;
    }
    
    public long getWins() {
        return wins;
    }
    
    public void setWins(long wins) {
        this.wins = wins;
    }
    
    public long getDraws() {
        return draws;
    }
    
    public void setDraws(long draws) {
        this.draws = draws;
    }
    
    public long getLosses() {
        return losses;
    }
    
    public void setLosses(long losses) {
        this.losses = losses;
    }
    
    public int getGoalsScored() {
        return goalsScored;
    }
    
    public void setGoalsScored(int goalsScored) {
        this.goalsScored = goalsScored;
    }
    
    public int getGoalsConceded() {
        return goalsConceded;
    }
    
    public void setGoalsConceded(int goalsConceded) {
        this.goalsConceded = goalsConceded;
    }
    
    public double getTrainingAttendanceRate() {
        return trainingAttendanceRate;
    }
    
    public void setTrainingAttendanceRate(double trainingAttendanceRate) {
        this.trainingAttendanceRate = trainingAttendanceRate;
    }
}
