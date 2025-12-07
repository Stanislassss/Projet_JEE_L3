package com.football.service;

import com.football.dto.*;
import com.football.exception.BusinessException;
import com.football.exception.ResourceNotFoundException;
import com.football.model.*;
import com.football.repository.MatchRepository;
import com.football.repository.PlayerRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des matchs.
 * 
 * <p>Cette classe contient la logique métier pour les opérations
 * sur les matchs : création, modification, suppression,
 * gestion de la composition et enregistrement des résultats.</p>
 * 
 * <p>Annotations :</p>
 * <ul>
 *   <li>@Stateless : EJB sans état pour la gestion transactionnelle</li>
 *   <li>@Transactional : Gestion automatique des transactions</li>
 * </ul>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
@Stateless
@Transactional
public class MatchService {

    private static final Logger LOGGER = Logger.getLogger(MatchService.class.getName());

    @Inject
    private MatchRepository matchRepository;

    @Inject
    private PlayerRepository playerRepository;

    /**
     * Crée un nouveau match.
     * 
     * @param dto les données du match
     * @return le DTO du match créé
     * @throws BusinessException si les données sont invalides
     */
    public MatchDTO createMatch(MatchDTO dto) {
        LOGGER.info("Création d'un nouveau match contre " + dto.getOpponent());

        // Validation : la date doit être dans le futur
        if (dto.getMatchDate() != null && dto.getMatchDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException("La date du match doit être dans le futur");
        }

        Match match = new Match(
            dto.getOpponent(),
            dto.getMatchDate(),
            dto.getLocation(),
            dto.getMatchType(),
            dto.getCompetition()
        );
        match.setNotes(dto.getNotes());

        match = matchRepository.create(match);
        
        return convertToDTO(match);
    }

    /**
     * Met à jour un match existant.
     * 
     * @param id l'identifiant du match
     * @param dto les nouvelles données
     * @return le DTO du match mis à jour
     * @throws ResourceNotFoundException si le match n'existe pas
     * @throws BusinessException si les données sont invalides
     */
    public MatchDTO updateMatch(Long id, MatchDTO dto) {
        LOGGER.info("Mise à jour du match ID : " + id);

        Match match = matchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Match non trouvé avec l'ID : " + id));

        // Validation : ne pas modifier un match passé avec résultat
        if (match.isPast() && match.hasResult()) {
            throw new BusinessException("Impossible de modifier un match terminé avec résultat enregistré");
        }

        match.setOpponent(dto.getOpponent());
        match.setMatchDate(dto.getMatchDate());
        match.setLocation(dto.getLocation());
        match.setMatchType(dto.getMatchType());
        match.setCompetition(dto.getCompetition());
        match.setNotes(dto.getNotes());

        match = matchRepository.update(match);
        
        return convertToDTO(match);
    }

    /**
     * Supprime un match.
     * 
     * @param id l'identifiant du match
     * @throws ResourceNotFoundException si le match n'existe pas
     */
    public void deleteMatch(Long id) {
        LOGGER.info("Suppression du match ID : " + id);

        Match match = matchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Match non trouvé avec l'ID : " + id));

        matchRepository.delete(match);
    }

    /**
     * Récupère un match par son ID.
     * 
     * @param id l'identifiant du match
     * @return le DTO du match
     * @throws ResourceNotFoundException si le match n'existe pas
     */
    public MatchDTO getMatchById(Long id) {
        LOGGER.info("Récupération du match ID : " + id);

        Match match = matchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Match non trouvé avec l'ID : " + id));

        return convertToDTO(match);
    }

    /**
     * Récupère tous les matchs.
     * 
     * @return liste des DTOs de matchs
     */
    public List<MatchDTO> getAllMatches() {
        LOGGER.info("Récupération de tous les matchs");
        
        List<Match> matches = matchRepository.findAll();
        return matches.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère les matchs à venir.
     * 
     * @return liste des DTOs de matchs futurs
     */
    public List<MatchDTO> getUpcomingMatches() {
        LOGGER.info("Récupération des matchs à venir");
        
        List<Match> matches = matchRepository.findUpcoming();
        return matches.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Récupère les matchs passés.
     * 
     * @return liste des DTOs de matchs passés
     */
    public List<MatchDTO> getPastMatches() {
        LOGGER.info("Récupération des matchs passés");
        
        List<Match> matches = matchRepository.findPast();
        return matches.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Recherche les matchs par compétition.
     * 
     * @param competition nom de la compétition
     * @return liste des DTOs de matchs
     */
    public List<MatchDTO> getMatchesByCompetition(String competition) {
        LOGGER.info("Recherche des matchs pour la compétition : " + competition);
        
        List<Match> matches = matchRepository.findByCompetition(competition);
        return matches.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Définit la composition de l'équipe pour un match.
     * 
     * @param matchId l'identifiant du match
     * @param lineupRequest la composition (titulaires et remplaçants)
     * @return le DTO du match avec la composition
     * @throws ResourceNotFoundException si le match ou des joueurs n'existent pas
     * @throws BusinessException si la composition est invalide
     */
    public MatchDTO setLineup(Long matchId, LineupRequest lineupRequest) {
        LOGGER.info("Définition de la composition pour le match ID : " + matchId);

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match non trouvé avec l'ID : " + matchId));

        // Validation : ne pas modifier la composition d'un match terminé
        if (match.isPast()) {
            throw new BusinessException("Impossible de modifier la composition d'un match terminé");
        }

        // Validation : un joueur ne peut pas être titulaire ET remplaçant
        Set<Long> intersection = new HashSet<>(lineupRequest.getStarterIds());
        intersection.retainAll(lineupRequest.getSubstituteIds());
        if (!intersection.isEmpty()) {
            throw new BusinessException("Un joueur ne peut pas être à la fois titulaire et remplaçant");
        }

        // Charger les joueurs titulaires
        Set<Player> starters = new HashSet<>();
        for (Long playerId : lineupRequest.getStarterIds()) {
            Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Joueur non trouvé avec l'ID : " + playerId));
            starters.add(player);
        }

        // Charger les joueurs remplaçants
        Set<Player> substitutes = new HashSet<>();
        for (Long playerId : lineupRequest.getSubstituteIds()) {
            Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Joueur non trouvé avec l'ID : " + playerId));
            substitutes.add(player);
        }

        match.setStarters(starters);
        match.setSubstitutes(substitutes);

        match = matchRepository.update(match);
        
        return convertToDTO(match);
    }

    /**
     * Enregistre le résultat d'un match.
     * 
     * @param matchId l'identifiant du match
     * @param resultDTO le résultat du match
     * @return le DTO du match avec le résultat
     * @throws ResourceNotFoundException si le match n'existe pas
     * @throws BusinessException si le résultat est invalide
     */
    public MatchDTO setResult(Long matchId, MatchResultDTO resultDTO) {
        LOGGER.info("Enregistrement du résultat pour le match ID : " + matchId);

        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match non trouvé avec l'ID : " + matchId));

        // Validation : vérifier que tous les buteurs font partie de la composition
        if (resultDTO.getScorerIds() != null && !resultDTO.getScorerIds().isEmpty()) {
            Set<Long> allPlayerIds = new HashSet<>();
            match.getStarters().forEach(p -> allPlayerIds.add(p.getId()));
            match.getSubstitutes().forEach(p -> allPlayerIds.add(p.getId()));

            for (Long scorerId : resultDTO.getScorerIds()) {
                if (!allPlayerIds.contains(scorerId)) {
                    throw new BusinessException("Le buteur ID " + scorerId + " ne fait pas partie de la composition");
                }
            }
        }

        // Validation : le nombre de buteurs doit correspondre au nombre de buts
        if (resultDTO.getScorerIds() != null) {
            int scorersCount = resultDTO.getScorerIds().size();
            if (scorersCount != resultDTO.getGoalsFor()) {
                throw new BusinessException("Le nombre de buteurs (" + scorersCount + 
                    ") doit correspondre au nombre de buts marqués (" + resultDTO.getGoalsFor() + ")");
            }
        }

        MatchResult result = new MatchResult(
            resultDTO.getGoalsFor(),
            resultDTO.getGoalsAgainst(),
            resultDTO.getScorerIds(),
            resultDTO.getNotes()
        );

        match.setResult(result);
        match = matchRepository.update(match);
        
        return convertToDTO(match);
    }

    /**
     * Convertit une entité Match en MatchDTO.
     * 
     * @param match l'entité à convertir
     * @return le DTO correspondant
     */
    private MatchDTO convertToDTO(Match match) {
        MatchDTO dto = new MatchDTO();
        dto.setId(match.getId());
        dto.setOpponent(match.getOpponent());
        dto.setMatchDate(match.getMatchDate());
        dto.setLocation(match.getLocation());
        dto.setMatchType(match.getMatchType());
        dto.setCompetition(match.getCompetition());
        dto.setNotes(match.getNotes());
        dto.setCreatedAt(match.getCreatedAt());
        dto.setUpdatedAt(match.getUpdatedAt());

        // Convertir les starters
        if (match.getStarters() != null) {
            Set<Long> starterIds = match.getStarters().stream()
                .map(Player::getId)
                .collect(Collectors.toSet());
            dto.setStarterIds(starterIds);
        }

        // Convertir les substitutes
        if (match.getSubstitutes() != null) {
            Set<Long> substituteIds = match.getSubstitutes().stream()
                .map(Player::getId)
                .collect(Collectors.toSet());
            dto.setSubstituteIds(substituteIds);
        }

        // Convertir le résultat
        if (match.getResult() != null) {
            MatchResult result = match.getResult();
            MatchResultDTO resultDTO = new MatchResultDTO();
            resultDTO.setGoalsFor(result.getGoalsFor());
            resultDTO.setGoalsAgainst(result.getGoalsAgainst());
            resultDTO.setScorerIds(result.getScorerIds());
            resultDTO.setNotes(result.getNotes());
            dto.setResult(resultDTO);
        }

        return dto;
    }
}
