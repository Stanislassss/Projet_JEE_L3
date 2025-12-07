package com.football.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Value Object représentant le résultat d'un match.
 * 
 * <p>Cette classe est embarquée (Embeddable) dans l'entité Match.
 * Elle encapsule les informations du résultat : score et buteurs.</p>
 * 
 * <p>Note : Cette classe utilise @ElementCollection pour stocker
 * la liste des buteurs dans une table séparée.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
@Embeddable
public class MatchResult {

    /**
     * Nombre de buts marqués par notre équipe.
     */
    @Min(value = 0, message = "Le score ne peut pas être négatif")
    @Column(name = "goals_for")
    private Integer goalsFor;

    /**
     * Nombre de buts encaissés.
     */
    @Min(value = 0, message = "Le score ne peut pas être négatif")
    @Column(name = "goals_against")
    private Integer goalsAgainst;

    /**
     * Liste des IDs des joueurs ayant marqué un but.
     * Stockée dans une table séparée (match_scorers).
     */
    @ElementCollection
    @CollectionTable(
        name = "match_scorers",
        joinColumns = @JoinColumn(name = "match_id")
    )
    @Column(name = "player_id")
    private List<Long> scorerIds = new ArrayList<>();

    /**
     * Notes sur le match (performance générale, incidents, etc.).
     */
    @Column(name = "result_notes", length = 500)
    private String notes;

    // Constructeurs

    /**
     * Constructeur par défaut requis par JPA.
     */
    public MatchResult() {
    }

    /**
     * Constructeur avec score uniquement.
     * 
     * @param goalsFor buts marqués
     * @param goalsAgainst buts encaissés
     */
    public MatchResult(Integer goalsFor, Integer goalsAgainst) {
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
    }

    /**
     * Constructeur complet.
     * 
     * @param goalsFor buts marqués
     * @param goalsAgainst buts encaissés
     * @param scorerIds liste des IDs des buteurs
     * @param notes notes sur le match
     */
    public MatchResult(Integer goalsFor, Integer goalsAgainst, 
                       List<Long> scorerIds, String notes) {
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
        this.scorerIds = scorerIds != null ? new ArrayList<>(scorerIds) : new ArrayList<>();
        this.notes = notes;
    }

    // Méthodes utilitaires

    /**
     * Ajoute un buteur à la liste.
     * 
     * @param playerId ID du joueur buteur
     */
    public void addScorer(Long playerId) {
        if (playerId != null) {
            this.scorerIds.add(playerId);
        }
    }

    /**
     * Retire un buteur de la liste.
     * 
     * @param playerId ID du joueur à retirer
     */
    public void removeScorer(Long playerId) {
        this.scorerIds.remove(playerId);
    }

    /**
     * Vérifie si le match est une victoire.
     * 
     * @return true si goalsFor > goalsAgainst
     */
    public boolean isWin() {
        return goalsFor != null && goalsAgainst != null && goalsFor > goalsAgainst;
    }

    /**
     * Vérifie si le match est un match nul.
     * 
     * @return true si goalsFor == goalsAgainst
     */
    public boolean isDraw() {
        return goalsFor != null && goalsAgainst != null && goalsFor.equals(goalsAgainst);
    }

    /**
     * Vérifie si le match est une défaite.
     * 
     * @return true si goalsFor < goalsAgainst
     */
    public boolean isLoss() {
        return goalsFor != null && goalsAgainst != null && goalsFor < goalsAgainst;
    }

    /**
     * Retourne la différence de buts.
     * 
     * @return différence (goalsFor - goalsAgainst)
     */
    public Integer getGoalDifference() {
        if (goalsFor != null && goalsAgainst != null) {
            return goalsFor - goalsAgainst;
        }
        return null;
    }

    // Getters et Setters

    public Integer getGoalsFor() {
        return goalsFor;
    }

    public void setGoalsFor(Integer goalsFor) {
        this.goalsFor = goalsFor;
    }

    public Integer getGoalsAgainst() {
        return goalsAgainst;
    }

    public void setGoalsAgainst(Integer goalsAgainst) {
        this.goalsAgainst = goalsAgainst;
    }

    public List<Long> getScorerIds() {
        return scorerIds;
    }

    public void setScorerIds(List<Long> scorerIds) {
        this.scorerIds = scorerIds != null ? new ArrayList<>(scorerIds) : new ArrayList<>();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "goalsFor=" + goalsFor +
                ", goalsAgainst=" + goalsAgainst +
                ", scorersCount=" + (scorerIds != null ? scorerIds.size() : 0) +
                ", outcome=" + (isWin() ? "WIN" : isDraw() ? "DRAW" : isLoss() ? "LOSS" : "N/A") +
                '}';
    }
}
