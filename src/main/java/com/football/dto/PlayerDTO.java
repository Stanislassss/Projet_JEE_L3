package com.football.dto;

import com.football.model.Player;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * Data Transfer Object pour l'entité Player.
 * 
 * Utilisé pour transférer les données entre la couche API REST et les clients.
 * Sépare la représentation externe des entités JPA internes.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
public class PlayerDTO {

    private Long id;

    @NotNull(message = "Le prénom est obligatoire")
    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String firstName;

    @NotNull(message = "Le nom est obligatoire")
    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String lastName;

    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateOfBirth;

    @NotNull(message = "La position est obligatoire")
    private Player.Position position;

    @NotNull(message = "Le numéro de maillot est obligatoire")
    @Min(value = 1, message = "Le numéro de maillot doit être au minimum 1")
    @Max(value = 99, message = "Le numéro de maillot doit être au maximum 99")
    private Integer jerseyNumber;

    private String photo;

    @Pattern(
        regexp = "^[+]?[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$",
        message = "Le numéro de téléphone n'est pas valide"
    )
    private String phone;

    @Email(message = "L'adresse email n'est pas valide")
    private String email;

    private Integer age;
    private String fullName;

    // ==================== Constructeurs ====================

    public PlayerDTO() {
    }

    /**
     * Constructeur depuis une entité Player.
     * 
     * @param player l'entité Player source
     */
    public PlayerDTO(Player player) {
        if (player != null) {
            this.id = player.getId();
            this.firstName = player.getFirstName();
            this.lastName = player.getLastName();
            this.dateOfBirth = player.getDateOfBirth();
            this.position = player.getPosition();
            this.jerseyNumber = player.getJerseyNumber();
            this.photo = player.getPhoto();
            this.phone = player.getPhone();
            this.email = player.getEmail();
            this.age = player.getAge();
            this.fullName = player.getFullName();
        }
    }

    /**
     * Convertit ce DTO en entité Player.
     * 
     * @return une nouvelle instance de Player
     */
    public Player toEntity() {
        Player player = new Player();
        player.setId(this.id);
        player.setFirstName(this.firstName);
        player.setLastName(this.lastName);
        player.setDateOfBirth(this.dateOfBirth);
        player.setPosition(this.position);
        player.setJerseyNumber(this.jerseyNumber);
        player.setPhoto(this.photo);
        player.setPhone(this.phone);
        player.setEmail(this.email);
        return player;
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

    public Player.Position getPosition() {
        return position;
    }

    public void setPosition(Player.Position position) {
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

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
