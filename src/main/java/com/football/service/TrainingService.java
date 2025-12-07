package com.football.service;

import com.football.dto.AttendanceRequest;
import com.football.dto.PlayerDTO;
import com.football.dto.TrainingDTO;
import com.football.exception.BusinessException;
import com.football.exception.ResourceNotFoundException;
import com.football.model.Player;
import com.football.model.Training;
import com.football.model.TrainingType;
import com.football.repository.PlayerRepository;
import com.football.repository.TrainingRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des entraînements.
 * 
 * <p>Implémente la logique métier et les règles de gestion pour les entraînements.</p>
 * 
 * <p>Annotations:</p>
 * <ul>
 *   <li>@Stateless: Bean EJB sans état, thread-safe</li>
 *   <li>@Transactional: Gestion automatique des transactions</li>
 * </ul>
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01-01
 */
@Stateless
@Transactional
public class TrainingService {

    private static final Logger LOGGER = Logger.getLogger(TrainingService.class.getName());

    @Inject
    private TrainingRepository trainingRepository;

    @Inject
    private PlayerRepository playerRepository;

    /**
     * Crée un nouvel entraînement.
     * 
     * @param dto DTO contenant les données de l'entraînement
     * @return DTO de l'entraînement créé
     * @throws BusinessException si les données sont invalides
     */
    public TrainingDTO createTraining(TrainingDTO dto) {
        LOGGER.info("Création d'un nouvel entraînement: " + dto);

        // Validation métier
        validateTrainingData(dto);

        // Conversion DTO → Entity
        Training training = new Training();
        training.setDate(dto.getDate());
        training.setLocation(dto.getLocation());
        training.setDuration(dto.getDuration());
        training.setType(dto.getType());
        training.setNotes(dto.getNotes());

        // Ajout des joueurs présents si spécifiés
        if (dto.getAttendeeIds() != null && !dto.getAttendeeIds().isEmpty()) {
            Set<Player> attendees = loadPlayersByIds(dto.getAttendeeIds());
            attendees.forEach(training::addAttendee);
        }

        // Persistance
        Training created = trainingRepository.create(training);

        // Conversion Entity → DTO
        return convertToDTO(created);
    }

    /**
     * Récupère tous les entraînements.
     * 
     * @return Liste des entraînements
     */
    public List<TrainingDTO> getAllTrainings() {
        LOGGER.fine("Récupération de tous les entraînements");
        return trainingRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les entraînements à venir.
     * 
     * @return Liste des entraînements futurs
     */
    public List<TrainingDTO> getUpcomingTrainings() {
        LOGGER.fine("Récupération des entraînements à venir");
        return trainingRepository.findUpcoming().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère un entraînement par son ID.
     * 
     * @param id ID de l'entraînement
     * @return DTO de l'entraînement
     * @throws ResourceNotFoundException si l'entraînement n'existe pas
     */
    public TrainingDTO getTrainingById(Long id) {
        LOGGER.fine("Récupération de l'entraînement ID: " + id);
        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entraînement introuvable avec l'ID: " + id));
        return convertToDTO(training);
    }

    /**
     * Récupère les entraînements par type.
     * 
     * @param type Type d'entraînement
     * @return Liste des entraînements du type spécifié
     */
    public List<TrainingDTO> getTrainingsByType(TrainingType type) {
        LOGGER.fine("Récupération des entraînements de type: " + type);
        return trainingRepository.findByType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les entraînements dans une plage de dates.
     * 
     * @param startDate Date de début
     * @param endDate Date de fin
     * @return Liste des entraînements
     */
    public List<TrainingDTO> getTrainingsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        LOGGER.fine("Récupération des entraînements entre " + startDate + " et " + endDate);
        return trainingRepository.findByDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Met à jour un entraînement existant.
     * 
     * @param id ID de l'entraînement
     * @param dto Nouvelles données
     * @return DTO de l'entraînement mis à jour
     * @throws ResourceNotFoundException si l'entraînement n'existe pas
     */
    public TrainingDTO updateTraining(Long id, TrainingDTO dto) {
        LOGGER.info("Mise à jour de l'entraînement ID: " + id);

        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entraînement introuvable avec l'ID: " + id));

        // Validation métier
        validateTrainingData(dto);

        // Mise à jour des champs
        training.setDate(dto.getDate());
        training.setLocation(dto.getLocation());
        training.setDuration(dto.getDuration());
        training.setType(dto.getType());
        training.setNotes(dto.getNotes());

        Training updated = trainingRepository.update(training);
        return convertToDTO(updated);
    }

    /**
     * Marque la présence des joueurs à un entraînement.
     * 
     * @param trainingId ID de l'entraînement
     * @param request Liste des IDs des joueurs présents
     * @return DTO de l'entraînement mis à jour
     * @throws ResourceNotFoundException si l'entraînement n'existe pas
     */
    public TrainingDTO markAttendance(Long trainingId, AttendanceRequest request) {
        LOGGER.info("Marquage de la présence pour l'entraînement ID: " + trainingId);

        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new ResourceNotFoundException("Entraînement introuvable avec l'ID: " + trainingId));

        // Charger les joueurs
        Set<Player> players = loadPlayersByIds(request.getPlayerIds());

        // Nettoyer les anciennes présences et ajouter les nouvelles
        training.clearAttendees();
        players.forEach(training::addAttendee);

        Training updated = trainingRepository.update(training);
        return convertToDTO(updated);
    }

    /**
     * Supprime un entraînement.
     * 
     * @param id ID de l'entraînement à supprimer
     * @throws ResourceNotFoundException si l'entraînement n'existe pas
     */
    public void deleteTraining(Long id) {
        LOGGER.info("Suppression de l'entraînement ID: " + id);
        boolean deleted = trainingRepository.delete(id);
        if (!deleted) {
            throw new ResourceNotFoundException("Entraînement introuvable avec l'ID: " + id);
        }
    }

    // ===============================================
    // Méthodes privées
    // ===============================================

    /**
     * Valide les données métier de l'entraînement.
     * 
     * @param dto DTO à valider
     * @throws BusinessException si les données sont invalides
     */
    private void validateTrainingData(TrainingDTO dto) {
        // La date ne doit pas être trop ancienne
        if (dto.getDate() != null && dto.getDate().isBefore(LocalDateTime.now().minusYears(1))) {
            throw new BusinessException("La date de l'entraînement ne peut pas être antérieure à un an");
        }

        // La durée doit être raisonnable
        if (dto.getDuration() != null && (dto.getDuration() < 15 || dto.getDuration() > 300)) {
            throw new BusinessException("La durée doit être entre 15 et 300 minutes");
        }
    }

    /**
     * Charge les joueurs par leurs IDs.
     * 
     * @param playerIds Set des IDs des joueurs
     * @return Set des joueurs chargés
     * @throws ResourceNotFoundException si un joueur n'existe pas
     */
    private Set<Player> loadPlayersByIds(Set<Long> playerIds) {
        Set<Player> players = new HashSet<>();
        for (Long playerId : playerIds) {
            Player player = playerRepository.findById(playerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Joueur introuvable avec l'ID: " + playerId));
            players.add(player);
        }
        return players;
    }

    /**
     * Convertit une entité Training en DTO.
     * 
     * @param training L'entité à convertir
     * @return Le DTO correspondant
     */
    private TrainingDTO convertToDTO(Training training) {
        TrainingDTO dto = new TrainingDTO();
        dto.setId(training.getId());
        dto.setDate(training.getDate());
        dto.setLocation(training.getLocation());
        dto.setDuration(training.getDuration());
        dto.setType(training.getType());
        dto.setNotes(training.getNotes());
        dto.setCreatedAt(training.getCreatedAt());
        dto.setUpdatedAt(training.getUpdatedAt());

        // Convertir les joueurs présents en DTO simplifiés
        Set<TrainingDTO.SimplePlayerDTO> attendeeDTOs = training.getAttendees().stream()
                .map(player -> new TrainingDTO.SimplePlayerDTO(
                        player.getId(),
                        player.getFirstName(),
                        player.getLastName(),
                        player.getPosition().name(),
                        player.getJerseyNumber()
                ))
                .collect(Collectors.toSet());

        dto.setAttendees(attendeeDTOs);
        dto.setAttendeeIds(training.getAttendees().stream()
                .map(Player::getId)
                .collect(Collectors.toSet()));

        return dto;
    }
}
