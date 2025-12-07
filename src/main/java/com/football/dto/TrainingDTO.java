package com.football.dto;

import com.football.model.TrainingType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * DTO (Data Transfer Object) pour l'entité Training.
 * 
 * <p>Utilisé pour transférer les données entre les couches REST et Service,
 * et pour sérialiser/désérialiser les entraînements en JSON.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01-01
 */
public class TrainingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @NotNull(message = "La date de l'entraînement ne peut pas être nulle")
    private LocalDateTime date;

    @NotNull(message = "Le lieu ne peut pas être nul")
    @Size(min = 2, max = 200, message = "Le lieu doit contenir entre 2 et 200 caractères")
    private String location;

    @NotNull(message = "La durée ne peut pas être nulle")
    private Integer duration;

    @NotNull(message = "Le type d'entraînement ne peut pas être nul")
    private TrainingType type;

    private String notes;

    /**
     * IDs des joueurs présents (pour éviter la sérialisation circulaire).
     */
    private Set<Long> attendeeIds = new HashSet<>();

    /**
     * Informations simplifiées des joueurs présents (optionnel).
     */
    private Set<SimplePlayerDTO> attendees = new HashSet<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ===============================================
    // Constructeurs
    // ===============================================

    public TrainingDTO() {
    }

    public TrainingDTO(Long id, LocalDateTime date, String location, Integer duration, TrainingType type) {
        this.id = id;
        this.date = date;
        this.location = location;
        this.duration = duration;
        this.type = type;
    }

    // ===============================================
    // Getters et Setters
    // ===============================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public TrainingType getType() {
        return type;
    }

    public void setType(TrainingType type) {
        this.type = type;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Set<Long> getAttendeeIds() {
        return attendeeIds;
    }

    public void setAttendeeIds(Set<Long> attendeeIds) {
        this.attendeeIds = attendeeIds;
    }

    public Set<SimplePlayerDTO> getAttendees() {
        return attendees;
    }

    public void setAttendees(Set<SimplePlayerDTO> attendees) {
        this.attendees = attendees;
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

    @Override
    public String toString() {
        return "TrainingDTO{" +
                "id=" + id +
                ", date=" + date +
                ", location='" + location + '\'' +
                ", duration=" + duration +
                ", type=" + type +
                ", attendeeCount=" + attendeeIds.size() +
                '}';
    }

    /**
     * Classe interne pour représenter un joueur de façon simplifiée.
     * Évite la sérialisation circulaire et réduit la taille des réponses JSON.
     */
    public static class SimplePlayerDTO implements Serializable {
        private Long id;
        private String firstName;
        private String lastName;
        private String position;
        private Integer jerseyNumber;

        public SimplePlayerDTO() {
        }

        public SimplePlayerDTO(Long id, String firstName, String lastName, String position, Integer jerseyNumber) {
            this.id = id;
            this.firstName = firstName;
            this.lastName = lastName;
            this.position = position;
            this.jerseyNumber = jerseyNumber;
        }

        // Getters et Setters

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }

        public String getPosition() {
            return position;
        }

        public void setPosition(String position) {
            this.position = position;
        }

        public Integer getJerseyNumber() {
            return jerseyNumber;
        }

        public void setJerseyNumber(Integer jerseyNumber) {
            this.jerseyNumber = jerseyNumber;
        }
    }
}
