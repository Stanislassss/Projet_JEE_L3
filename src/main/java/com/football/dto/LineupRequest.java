package com.football.dto;

import jakarta.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

/**
 * DTO pour définir la composition d'équipe d'un match.
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
public class LineupRequest {

    @NotNull(message = "La liste des titulaires est obligatoire")
    @Size(min = 1, max = 11, message = "Une équipe doit avoir entre 1 et 11 titulaires")
    private Set<Long> starterIds = new HashSet<>();

    @Size(max = 12, message = "Vous ne pouvez pas avoir plus de 12 remplaçants")
    private Set<Long> substituteIds = new HashSet<>();

    // Constructeurs

    public LineupRequest() {
    }

    public LineupRequest(Set<Long> starterIds, Set<Long> substituteIds) {
        this.starterIds = starterIds;
        this.substituteIds = substituteIds;
    }

    // Getters et Setters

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
}
