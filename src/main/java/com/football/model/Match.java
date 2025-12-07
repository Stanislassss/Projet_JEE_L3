package com.football.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant un match de football.
 * 
 * <p>Cette classe gère les informations d'un match incluant l'adversaire,
 * la date, le lieu, la composition de l'équipe et le résultat.</p>
 * 
 * <p>Relations JPA :</p>
 * <ul>
 *   <li>ManyToMany avec Player (composition d'équipe - titulaires)</li>
 *   <li>ManyToMany avec Player (remplaçants)</li>
 *   <li>Embedded avec MatchResult (résultat du match)</li>
 * </ul>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
@Entity
@Table(name = "matches")
@NamedQueries({
    @NamedQuery(
        name = "Match.findAll",
        query = "SELECT m FROM Match m ORDER BY m.matchDate DESC"
    ),
    @NamedQuery(
        name = "Match.findUpcoming",
        query = "SELECT m FROM Match m WHERE m.matchDate > CURRENT_TIMESTAMP ORDER BY m.matchDate ASC"
    ),
    @NamedQuery(
        name = "Match.findPast",
        query = "SELECT m FROM Match m WHERE m.matchDate <= CURRENT_TIMESTAMP ORDER BY m.matchDate DESC"
    ),
    @NamedQuery(
        name = "Match.findByCompetition",
        query = "SELECT m FROM Match m WHERE m.competition = :competition ORDER BY m.matchDate DESC"
    ),
    @NamedQuery(
        name = "Match.findByDateRange",
        query = "SELECT m FROM Match m WHERE m.matchDate BETWEEN :startDate AND :endDate ORDER BY m.matchDate ASC"
    )
})
public class Match {

    /**
     * Identifiant unique du match.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom de l'équipe adverse.
     * Ne peut pas être null ou vide.
     */
    @NotBlank(message = "Le nom de l'adversaire est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de l'adversaire doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, length = 100)
    private String opponent;

    /**
     * Date et heure du match.
     * Doit être dans le futur au moment de la création.
     */
    @NotNull(message = "La date du match est obligatoire")
    @Column(name = "match_date", nullable = false)
    private LocalDateTime matchDate;

    /**
     * Lieu où se déroule le match (stade, ville).
     */
    @NotBlank(message = "Le lieu du match est obligatoire")
    @Size(min = 2, max = 200, message = "Le lieu doit contenir entre 2 et 200 caractères")
    @Column(nullable = false, length = 200)
    private String location;

    /**
     * Type de match (domicile ou extérieur).
     */
    @NotNull(message = "Le type de match est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(name = "match_type", nullable = false, length = 20)
    private MatchType matchType;

    /**
     * Compétition dans laquelle se joue le match.
     */
    @NotBlank(message = "La compétition est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de la compétition doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, length = 100)
    private String competition;

    /**
     * Joueurs titulaires pour ce match.
     * Relation ManyToMany bidirectionnelle.
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "match_starters",
        joinColumns = @JoinColumn(name = "match_id"),
        inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    private Set<Player> starters = new HashSet<>();

    /**
     * Joueurs remplaçants pour ce match.
     * Relation ManyToMany bidirectionnelle.
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "match_substitutes",
        joinColumns = @JoinColumn(name = "match_id"),
        inverseJoinColumns = @JoinColumn(name = "player_id")
    )
    private Set<Player> substitutes = new HashSet<>();

    /**
     * Résultat du match (score et buteurs).
     * Objet embarqué (Value Object).
     */
    @Embedded
    private MatchResult result;

    /**
     * Notes ou observations sur le match.
     */
    @Column(length = 1000)
    private String notes;

    /**
     * Date de création de l'enregistrement.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de dernière modification.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs

    /**
     * Constructeur par défaut requis par JPA.
     */
    public Match() {
    }

    /**
     * Constructeur avec paramètres essentiels.
     * 
     * @param opponent nom de l'adversaire
     * @param matchDate date et heure du match
     * @param location lieu du match
     * @param matchType type de match (HOME/AWAY)
     * @param competition nom de la compétition
     */
    public Match(String opponent, LocalDateTime matchDate, String location, 
                 MatchType matchType, String competition) {
        this.opponent = opponent;
        this.matchDate = matchDate;
        this.location = location;
        this.matchType = matchType;
        this.competition = competition;
    }

    // Lifecycle Callbacks

    /**
     * Callback exécuté avant la persistance de l'entité.
     * Initialise la date de création.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Callback exécuté avant la mise à jour de l'entité.
     * Met à jour la date de modification.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Méthodes utilitaires pour gérer les relations bidirectionnelles

    /**
     * Ajoute un joueur aux titulaires.
     * 
     * @param player le joueur à ajouter
     */
    public void addStarter(Player player) {
        this.starters.add(player);
    }

    /**
     * Retire un joueur des titulaires.
     * 
     * @param player le joueur à retirer
     */
    public void removeStarter(Player player) {
        this.starters.remove(player);
    }

    /**
     * Ajoute un joueur aux remplaçants.
     * 
     * @param player le joueur à ajouter
     */
    public void addSubstitute(Player player) {
        this.substitutes.add(player);
    }

    /**
     * Retire un joueur des remplaçants.
     * 
     * @param player le joueur à retirer
     */
    public void removeSubstitute(Player player) {
        this.substitutes.remove(player);
    }

    /**
     * Vérifie si le match est terminé.
     * 
     * @return true si le match est dans le passé
     */
    public boolean isPast() {
        return matchDate != null && matchDate.isBefore(LocalDateTime.now());
    }

    /**
     * Vérifie si le résultat a été enregistré.
     * 
     * @return true si le résultat existe
     */
    public boolean hasResult() {
        return result != null;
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

    public Set<Player> getStarters() {
        return starters;
    }

    public void setStarters(Set<Player> starters) {
        this.starters = starters;
    }

    public Set<Player> getSubstitutes() {
        return substitutes;
    }

    public void setSubstitutes(Set<Player> substitutes) {
        this.substitutes = substitutes;
    }

    public MatchResult getResult() {
        return result;
    }

    public void setResult(MatchResult result) {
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Match{" +
                "id=" + id +
                ", opponent='" + opponent + '\'' +
                ", matchDate=" + matchDate +
                ", location='" + location + '\'' +
                ", matchType=" + matchType +
                ", competition='" + competition + '\'' +
                ", startersCount=" + (starters != null ? starters.size() : 0) +
                ", substitutesCount=" + (substitutes != null ? substitutes.size() : 0) +
                ", hasResult=" + hasResult() +
                '}';
    }
}
