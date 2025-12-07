package com.football.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * DTO pour gérer les présences aux entraînements.
 * 
 * <p>Contient la liste des IDs des joueurs présents à un entraînement.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01-01
 */
public class AttendanceRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Liste des IDs des joueurs présents.
     */
    @NotNull(message = "La liste des présents ne peut pas être nulle")
    @NotEmpty(message = "La liste des présents ne peut pas être vide")
    private Set<Long> playerIds;

    // ===============================================
    // Constructeurs
    // ===============================================

    public AttendanceRequest() {
    }

    public AttendanceRequest(Set<Long> playerIds) {
        this.playerIds = playerIds;
    }

    // ===============================================
    // Getters et Setters
    // ===============================================

    public Set<Long> getPlayerIds() {
        return playerIds;
    }

    public void setPlayerIds(Set<Long> playerIds) {
        this.playerIds = playerIds;
    }

    @Override
    public String toString() {
        return "AttendanceRequest{" +
                "playerIds=" + playerIds +
                '}';
    }
}
