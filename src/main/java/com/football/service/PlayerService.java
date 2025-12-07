package com.football.service;

import com.football.dto.PlayerDTO;
import com.football.exception.BusinessException;
import com.football.exception.ResourceNotFoundException;
import com.football.model.Player;
import com.football.model.Player.Position;
import com.football.repository.PlayerRepository;
import com.football.config.Transactional;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des joueurs.
 * 
 * Cette classe contient toute la logique métier liée aux joueurs :
 * - Validation des règles métier (numéro de maillot unique, etc.)
 * - Transformation entre entités et DTOs
 * - Orchestration des opérations CRUD
 * 
 * Pattern : Service Layer (Business Logic Layer)
 * Transaction : Gérée par l'intercepteur CDI TransactionInterceptor
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
@ApplicationScoped
@Transactional
public class PlayerService {

    @Inject
    private PlayerRepository playerRepository;

    /**
     * Crée un nouveau joueur.
     * 
     * Règles métier appliquées :
     * - Le numéro de maillot doit être unique
     * - Toutes les validations Bean Validation sont vérifiées
     * 
     * @param playerDTO les données du joueur à créer
     * @return le DTO du joueur créé avec son ID
     * @throws BusinessException si le numéro de maillot est déjà utilisé
     */
    public PlayerDTO createPlayer(@Valid @NotNull PlayerDTO playerDTO) {
        // Vérifier que le numéro de maillot n'est pas déjà utilisé
        if (playerRepository.isJerseyNumberTaken(playerDTO.getJerseyNumber())) {
            throw new BusinessException(
                "Le numéro de maillot " + playerDTO.getJerseyNumber() + " est déjà utilisé",
                "JERSEY_NUMBER_ALREADY_TAKEN"
            );
        }

        // Convertir DTO -> Entité
        Player player = playerDTO.toEntity();

        // Persister l'entité
        player = playerRepository.create(player);

        // Retourner le DTO avec l'ID généré
        return new PlayerDTO(player);
    }

    /**
     * Récupère un joueur par son identifiant.
     * 
     * @param id l'identifiant du joueur
     * @return le DTO du joueur
     * @throws ResourceNotFoundException si le joueur n'existe pas
     */
    public PlayerDTO getPlayerById(@NotNull Long id) {
        Player player = playerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Joueur", "id", id));
        return new PlayerDTO(player);
    }

    /**
     * Récupère tous les joueurs.
     * 
     * @return liste des DTOs de tous les joueurs
     */
    public List<PlayerDTO> getAllPlayers() {
        return playerRepository.findAll()
            .stream()
            .map(PlayerDTO::new)
            .collect(Collectors.toList());
    }

    /**
     * Récupère les joueurs par position.
     * 
     * @param position la position recherchée
     * @return liste des DTOs des joueurs ayant cette position
     */
    public List<PlayerDTO> getPlayersByPosition(@NotNull Position position) {
        return playerRepository.findByPosition(position)
            .stream()
            .map(PlayerDTO::new)
            .collect(Collectors.toList());
    }

    /**
     * Met à jour un joueur existant.
     * 
     * Règles métier appliquées :
     * - Le joueur doit exister
     * - Le nouveau numéro de maillot doit être unique (si changé)
     * 
     * @param id l'identifiant du joueur à modifier
     * @param playerDTO les nouvelles données du joueur
     * @return le DTO du joueur mis à jour
     * @throws ResourceNotFoundException si le joueur n'existe pas
     * @throws BusinessException si le numéro de maillot est déjà utilisé
     */
    public PlayerDTO updatePlayer(@NotNull Long id, @Valid @NotNull PlayerDTO playerDTO) {
        // Vérifier que le joueur existe
        Player existingPlayer = playerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Joueur", "id", id));

        // Vérifier que le numéro de maillot n'est pas utilisé par un autre joueur
        if (playerRepository.isJerseyNumberTakenByOther(playerDTO.getJerseyNumber(), id)) {
            throw new BusinessException(
                "Le numéro de maillot " + playerDTO.getJerseyNumber() + " est déjà utilisé par un autre joueur",
                "JERSEY_NUMBER_ALREADY_TAKEN"
            );
        }

        // Mettre à jour les champs
        existingPlayer.setFirstName(playerDTO.getFirstName());
        existingPlayer.setLastName(playerDTO.getLastName());
        existingPlayer.setDateOfBirth(playerDTO.getDateOfBirth());
        existingPlayer.setPosition(playerDTO.getPosition());
        existingPlayer.setJerseyNumber(playerDTO.getJerseyNumber());
        existingPlayer.setPhoto(playerDTO.getPhoto());
        existingPlayer.setPhone(playerDTO.getPhone());
        existingPlayer.setEmail(playerDTO.getEmail());

        // Persister les modifications
        existingPlayer = playerRepository.update(existingPlayer);

        return new PlayerDTO(existingPlayer);
    }

    /**
     * Supprime un joueur.
     * 
     * @param id l'identifiant du joueur à supprimer
     * @throws ResourceNotFoundException si le joueur n'existe pas
     */
    public void deletePlayer(@NotNull Long id) {
        if (!playerRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Joueur", "id", id);
        }
    }

    /**
     * Compte le nombre de joueurs par position.
     * 
     * @param position la position
     * @return le nombre de joueurs
     */
    public Long countPlayersByPosition(@NotNull Position position) {
        return playerRepository.countByPosition(position);
    }

    /**
     * Compte le nombre total de joueurs.
     * 
     * @return le nombre total de joueurs
     */
    public Long countAllPlayers() {
        return playerRepository.count();
    }

    /**
     * Vérifie si un numéro de maillot est disponible.
     * 
     * @param jerseyNumber le numéro à vérifier
     * @return true si le numéro est disponible, false sinon
     */
    public boolean isJerseyNumberAvailable(@NotNull Integer jerseyNumber) {
        return !playerRepository.isJerseyNumberTaken(jerseyNumber);
    }
}
