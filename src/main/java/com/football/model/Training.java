package com.football.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant un entraînement.
 * 
 * <p>Cette classe modélise les entraînements de l'équipe avec leurs informations
 * de base (date, lieu, durée, type) et les joueurs présents.</p>
 * 
 * <p>Relation ManyToMany avec Player via la table de jointure training_attendance.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01-01
 */
@Entity
@Table(name = "trainings")
@NamedQueries({
    @NamedQuery(
        name = "Training.findAll",
        query = "SELECT t FROM Training t ORDER BY t.date DESC"
    ),
    @NamedQuery(
        name = "Training.findUpcoming",
        query = "SELECT t FROM Training t WHERE t.date >= CURRENT_TIMESTAMP ORDER BY t.date ASC"
    ),
    @NamedQuery(
        name = "Training.findByDateRange",
        query = "SELECT t FROM Training t WHERE t.date BETWEEN :startDate AND :endDate ORDER BY t.date ASC"
    ),
    @NamedQuery(
        name = "Training.findByType",
        query = "SELECT t FROM Training t WHERE t.type = :type ORDER BY t.date DESC"
    )
})
public class Training implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identifiant unique de l'entraînement (généré automatiquement).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Date et heure de l'entraînement.
     * LocalDateTime est supporté nativement par JPA 2.2+.
     */
    @NotNull(message = "La date de l'entraînement ne peut pas être nulle")
    @Column(nullable = false)
    private LocalDateTime date;

    /**
     * Lieu de l'entraînement (ex: "Terrain principal", "Salle de musculation").
     */
    @NotNull(message = "Le lieu ne peut pas être nul")
    @Size(min = 2, max = 200, message = "Le lieu doit contenir entre 2 et 200 caractères")
    @Column(nullable = false, length = 200)
    private String location;

    /**
     * Durée de l'entraînement en minutes.
     */
    @NotNull(message = "La durée ne peut pas être nulle")
    @Column(nullable = false)
    private Integer duration;

    /**
     * Type d'entraînement (PHYSICAL, TECHNICAL, TACTICAL, RECOVERY).
     * Stocké en base comme STRING pour la lisibilité et la maintenabilité.
     */
    @NotNull(message = "Le type d'entraînement ne peut pas être nul")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TrainingType type;

    /**
     * Notes additionnelles sur l'entraînement (objectifs, exercices, remarques).
     */
    @Column(length = 1000)
    private String notes;

    /**
     * Joueurs présents à l'entraînement.
     * Relation ManyToMany bidirectionnelle (côté propriétaire).
     * Utilisation de Set pour optimiser les opérations de suppression.
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
        name = "training_attendance",
        joinColumns = @JoinColumn(name = "training_id"),
        inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    private Set<Player> attendees = new HashSet<>();

    /**
     * Date de création de l'enregistrement.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de dernière modification de l'enregistrement.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ===============================================
    // Méthodes du cycle de vie JPA
    // ===============================================

    /**
     * Méthode appelée automatiquement avant la persistance de l'entité.
     * Initialise les dates de création et de modification.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Méthode appelée automatiquement avant la mise à jour de l'entité.
     * Met à jour la date de modification.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ===============================================
    // Méthodes utilitaires pour gérer la relation ManyToMany
    // ===============================================

    /**
     * Ajoute un joueur à la liste des présents.
     * Synchronise les deux côtés de la relation bidirectionnelle.
     * 
     * @param player Le joueur à ajouter
     */
    public void addAttendee(Player player) {
        if (player != null) {
            this.attendees.add(player);
            player.getTrainings().add(this);
        }
    }

    /**
     * Retire un joueur de la liste des présents.
     * Synchronise les deux côtés de la relation bidirectionnelle.
     * 
     * @param player Le joueur à retirer
     */
    public void removeAttendee(Player player) {
        if (player != null) {
            this.attendees.remove(player);
            player.getTrainings().remove(this);
        }
    }

    /**
     * Retire tous les joueurs de la liste des présents.
     */
    public void clearAttendees() {
        // Synchronisation bidirectionnelle
        for (Player player : new HashSet<>(attendees)) {
            removeAttendee(player);
        }
    }

    // ===============================================
    // Constructeurs
    // ===============================================

    /**
     * Constructeur par défaut requis par JPA.
     */
    public Training() {
    }

    /**
     * Constructeur avec les champs obligatoires.
     * 
     * @param date Date et heure de l'entraînement
     * @param location Lieu de l'entraînement
     * @param duration Durée en minutes
     * @param type Type d'entraînement
     */
    public Training(LocalDateTime date, String location, Integer duration, TrainingType type) {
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

    public Set<Player> getAttendees() {
        return attendees;
    }

    public void setAttendees(Set<Player> attendees) {
        this.attendees = attendees;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // ===============================================
    // Méthodes equals, hashCode et toString
    // ===============================================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Training)) return false;
        Training training = (Training) o;
        return id != null && id.equals(training.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Training{" +
                "id=" + id +
                ", date=" + date +
                ", location='" + location + '\'' +
                ", duration=" + duration +
                ", type=" + type +
                ", attendeesCount=" + (attendees != null ? attendees.size() : 0) +
                '}';
    }
}
