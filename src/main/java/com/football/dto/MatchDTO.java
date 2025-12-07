package com.football.dto;

import com.football.model.MatchType;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * DTO (Data Transfer Object) pour les matchs.
 * 
 * <p>Utilisé pour les échanges de données entre la couche REST
 * et la couche service.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
public class MatchDTO {

    private Long id;

    @NotBlank(message = "Le nom de l'adversaire est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de l'adversaire doit contenir entre 2 et 100 caractères")
    private String opponent;

    @NotNull(message = "La date du match est obligatoire")
    private LocalDateTime matchDate;

    @NotBlank(message = "Le lieu du match est obligatoire")
    @Size(min = 2, max = 200, message = "Le lieu doit contenir entre 2 et 200 caractères")
    private String location;

    @NotNull(message = "Le type de match est obligatoire")
    private MatchType matchType;

    @NotBlank(message = "La compétition est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de la compétition doit contenir entre 2 et 100 caractères")
    private String competition;

    private Set<Long> starterIds = new HashSet<>();
    private Set<Long> substituteIds = new HashSet<>();
    
    private MatchResultDTO result;
    
    @Size(max = 1000, message = "Les notes ne peuvent pas dépasser 1000 caractères")
    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructeurs

    public MatchDTO() {
    }

    public MatchDTO(String opponent, LocalDateTime matchDate, String location, 
                    MatchType matchType, String competition) {
        this.opponent = opponent;
        this.matchDate = matchDate;
        this.location = location;
        this.matchType = matchType;
        this.competition = competition;
    }

    // Getters et Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOpponent() {
        return opponent;
    }

    public void setOpponent(String opponent) {
        this.opponent = opponent;
    }

    public LocalDateTime getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(LocalDateTime matchDate) {
        this.matchDate = matchDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public MatchType getMatchType() {
        return matchType;
    }

    public void setMatchType(MatchType matchType) {
        this.matchType = matchType;
    }

    public String getCompetition() {
        return competition;
    }

    public void setCompetition(String competition) {
        this.competition = competition;
    }

    public Set<Long> getStarterIds() {
        return starterIds;
    }

    public void setStarterIds(Set<Long> starterIds) {
        this.starterIds = starterIds;
    }

    public Set<Long> getSubstituteIds() {
        return substituteIds;
    }

    public void setSubstituteIds(Set<Long> substituteIds) {
        this.substituteIds = substituteIds;
    }

    public MatchResultDTO getResult() {
        return result;
    }

    public void setResult(MatchResultDTO result) {
        this.result = result;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
