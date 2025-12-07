package com.football.dto;

import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO pour le résultat d'un match.
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
public class MatchResultDTO {

    @NotNull(message = "Le nombre de buts marqués est obligatoire")
    @Min(value = 0, message = "Le score ne peut pas être négatif")
    private Integer goalsFor;

    @NotNull(message = "Le nombre de buts encaissés est obligatoire")
    @Min(value = 0, message = "Le score ne peut pas être négatif")
    private Integer goalsAgainst;

    private List<Long> scorerIds = new ArrayList<>();

    @Size(max = 500, message = "Les notes ne peuvent pas dépasser 500 caractères")
    private String notes;

    // Constructeurs

    public MatchResultDTO() {
    }

    public MatchResultDTO(Integer goalsFor, Integer goalsAgainst) {
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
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
        this.scorerIds = scorerIds;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
