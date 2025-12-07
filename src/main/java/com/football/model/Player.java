package com.football.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité JPA représentant un joueur de l'équipe.
 * 
 * Cette classe modélise les informations essentielles d'un joueur :
 * - Informations personnelles (nom, prénom, date de naissance)
 * - Informations sportives (position, numéro de maillot)
 * - Coordonnées de contact (téléphone, email)
 * - Photo du joueur (stockée en URL ou Base64)
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
@Entity
@Table(name = "players")
@NamedQueries({
    @NamedQuery(
        name = "Player.findAll",
        query = "SELECT p FROM Player p ORDER BY p.lastName, p.firstName"
    ),
    @NamedQuery(
        name = "Player.findByPosition",
        query = "SELECT p FROM Player p WHERE p.position = :position ORDER BY p.jerseyNumber"
    ),
    @NamedQuery(
        name = "Player.findByJerseyNumber",
        query = "SELECT p FROM Player p WHERE p.jerseyNumber = :jerseyNumber"
    ),
    @NamedQuery(
        name = "Player.countByPosition",
        query = "SELECT COUNT(p) FROM Player p WHERE p.position = :position"
    )
})
public class Player {

    /**
     * Identifiant unique du joueur (généré automatiquement).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * Prénom du joueur.
     * Obligatoire, entre 2 et 50 caractères.
     */
    @NotNull(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    /**
     * Nom de famille du joueur.
     * Obligatoire, entre 2 et 50 caractères.
     */
    @NotNull(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    /**
     * Date de naissance du joueur.
     * Obligatoire, doit être dans le passé.
     */
    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    /**
     * Position du joueur sur le terrain.
     * Valeurs possibles : GOALKEEPER, DEFENDER, MIDFIELDER, FORWARD
     */
    @NotNull(message = "La position est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(name = "position", nullable = false, length = 20)
    private Position position;

    /**
     * Numéro de maillot du joueur.
     * Doit être entre 1 et 99.
     */
    @NotNull(message = "Le numéro de maillot est obligatoire")
    @Min(value = 1, message = "Le numéro de maillot doit être au minimum 1")
    @Max(value = 99, message = "Le numéro de maillot doit être au maximum 99")
    @Column(name = "jersey_number", nullable = false)
    private Integer jerseyNumber;

    /**
     * URL ou chemin de la photo du joueur.
     * Optionnel.
     */
    @Column(name = "photo", length = 500)
    private String photo;

    /**
     * Numéro de téléphone du joueur.
     * Format validé par expression régulière (formats internationaux acceptés).
     */
    @Pattern(
        regexp = "^[+]?[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$",
        message = "Le numéro de téléphone n'est pas valide"
    )
    @Column(name = "phone", length = 20)
    private String phone;

    /**
     * Adresse email du joueur.
     * Format validé par l'annotation @Email.
     */
    @Email(message = "L'adresse email n'est pas valide")
    @Column(name = "email", length = 100)
    private String email;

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

    /**
     * Entraînements auxquels le joueur a participé.
     * Relation ManyToMany bidirectionnelle (côté inverse).
     */
    @ManyToMany(mappedBy = "attendees", fetch = FetchType.LAZY)
    private Set<Training> trainings = new HashSet<>();

    /**
     * Enumération des positions de joueur possibles.
     */
    public enum Position {
        GOALKEEPER("Gardien"),
        DEFENDER("Défenseur"),
        MIDFIELDER("Milieu"),
        FORWARD("Attaquant");

        private final String displayName;

        Position(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ==================== Constructeurs ====================

    /**
     * Constructeur par défaut requis par JPA.
     */
    public Player() {
    }

    /**
     * Constructeur avec paramètres essentiels.
     */
    public Player(String firstName, String lastName, LocalDate dateOfBirth, 
                  Position position, Integer jerseyNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.position = position;
        this.jerseyNumber = jerseyNumber;
    }

    // ==================== Callbacks JPA ====================

    /**
     * Callback JPA exécuté avant la persistance initiale.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Callback JPA exécuté avant chaque mise à jour.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ==================== Getters et Setters ====================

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

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public Integer getJerseyNumber() {
        return jerseyNumber;
    }

    public void setJerseyNumber(Integer jerseyNumber) {
        this.jerseyNumber = jerseyNumber;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public Set<Training> getTrainings() {
        return trainings;
    }

    public void setTrainings(Set<Training> trainings) {
        this.trainings = trainings;
    }

    // ==================== Méthodes utilitaires ====================

    /**
     * Calcule l'âge du joueur à partir de sa date de naissance.
     * 
     * @return l'âge en années
     */
    public int getAge() {
        if (dateOfBirth == null) {
            return 0;
        }
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    /**
     * Retourne le nom complet du joueur.
     * 
     * @return prénom + nom
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "Player{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", position=" + position +
                ", jerseyNumber=" + jerseyNumber +
                '}';
    }
}
