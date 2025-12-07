package com.football.service;

import com.football.dto.*;
import com.football.dto.TopScorersDTO.ScorerDTO;
import com.football.model.Match;
import com.football.model.Player;
import com.football.model.Training;
import com.football.repository.MatchRepository;
import com.football.repository.PlayerRepository;
import com.football.repository.TrainingRepository;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion du tableau de bord
 * 
 * <p>Ce service EJB agrège les données de tous les autres services pour fournir
 * une vue d'ensemble complète de l'équipe. Il calcule les statistiques,
 * identifie les prochains événements, et compile les performances.</p>
 * 
 * <p><strong>Fonctionnalités :</strong></p>
 * <ul>
 *   <li>Récupération du prochain match et entraînement</li>
 *   <li>Calcul des statistiques d'équipe (bilan, buts, présence)</li>
 *   <li>Classement des meilleurs buteurs</li>
 * </ul>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 6
 */
@Stateless
public class DashboardService {
    
    private static final Logger LOGGER = Logger.getLogger(DashboardService.class.getName());
    
    @Inject
    private EntityManager em;
    
    @Inject
    private PlayerRepository playerRepository;
    
    @Inject
    private MatchRepository matchRepository;
    
    @Inject
    private TrainingRepository trainingRepository;
    
    /**
     * Récupère toutes les données du tableau de bord
     * 
     * @return DTO contenant toutes les informations agrégées
     */
    public DashboardDTO getDashboardData() {
        LOGGER.log(Level.INFO, "Génération des données du tableau de bord");
        
        DashboardDTO dashboard = new DashboardDTO();
        
        // Récupérer le prochain match
        dashboard.setNextMatch(getNextMatch());
        
        // Récupérer le prochain entraînement
        dashboard.setNextTraining(getNextTraining());
        
        // Calculer les statistiques de l'équipe
        dashboard.setTeamStatistics(calculateTeamStatistics());
        
        // Récupérer le top 5 des buteurs
        dashboard.setTopScorers(getTopScorers());
        
        LOGGER.log(Level.INFO, "Tableau de bord généré avec succès");
        return dashboard;
    }
    
    /**
     * Récupère le prochain match planifié
     * 
     * @return DTO du prochain match, ou null si aucun
     */
    private MatchDTO getNextMatch() {
        List<Match> upcomingMatches = matchRepository.findUpcoming(1);
        
        if (upcomingMatches.isEmpty()) {
            LOGGER.log(Level.INFO, "Aucun match à venir trouvé");
            return null;
        }
        
        Match nextMatch = upcomingMatches.get(0);
        LOGGER.log(Level.INFO, "Prochain match trouvé : vs {0} le {1}", 
                  new Object[]{nextMatch.getOpponent(), nextMatch.getMatchDate()});
        
        return convertToMatchDTO(nextMatch);
    }
    
    /**
     * Récupère le prochain entraînement planifié
     * 
     * @return DTO du prochain entraînement, ou null si aucun
     */
    private TrainingDTO getNextTraining() {
        List<Training> upcomingTrainings = trainingRepository.findUpcoming(1);
        
        if (upcomingTrainings.isEmpty()) {
            LOGGER.log(Level.INFO, "Aucun entraînement à venir trouvé");
            return null;
        }
        
        Training nextTraining = upcomingTrainings.get(0);
        LOGGER.log(Level.INFO, "Prochain entraînement trouvé : {0} le {1}", 
                  new Object[]{nextTraining.getType(), nextTraining.getDate()});
        
        return convertToTrainingDTO(nextTraining);
    }
    
    /**
     * Calcule toutes les statistiques de l'équipe
     * 
     * @return DTO contenant les statistiques agrégées
     */
    private TeamStatisticsDTO calculateTeamStatistics() {
        LOGGER.log(Level.INFO, "Calcul des statistiques de l'équipe");
        
        TeamStatisticsDTO stats = new TeamStatisticsDTO();
        
        // Nombre total de joueurs
        stats.setTotalPlayers(playerRepository.count());
        
        // Statistiques des matchs
        List<Match> allMatches = matchRepository.findAll();
        List<Match> playedMatches = allMatches.stream()
            .filter(m -> m.getResult() != null)
            .collect(Collectors.toList());
        
        stats.setTotalMatches(playedMatches.size());
        
        // Calculer victoires, nuls, défaites
        long wins = 0, draws = 0, losses = 0;
        int goalsScored = 0, goalsConceded = 0;
        
        for (Match match : playedMatches) {
            if (match.getResult() != null) {
                goalsScored += match.getResult().getGoalsFor();
                goalsConceded += match.getResult().getGoalsAgainst();
                
                if (match.getResult().getGoalsFor() > match.getResult().getGoalsAgainst()) {
                    wins++;
                } else if (match.getResult().getGoalsFor() == match.getResult().getGoalsAgainst()) {
                    draws++;
                } else {
                    losses++;
                }
            }
        }
        
        stats.setWins(wins);
        stats.setDraws(draws);
        stats.setLosses(losses);
        stats.setGoalsScored(goalsScored);
        stats.setGoalsConceded(goalsConceded);
        
        // Calculer le taux de présence aux entraînements
        stats.setTrainingAttendanceRate(calculateAttendanceRate());
        
        LOGGER.log(Level.INFO, "Statistiques calculées : {0} joueurs, {1} matchs ({2}V/{3}N/{4}D)", 
                  new Object[]{stats.getTotalPlayers(), stats.getTotalMatches(), wins, draws, losses});
        
        return stats;
    }
    
    /**
     * Calcule le taux de présence moyen aux entraînements
     * 
     * @return Taux de présence en pourcentage (0-100)
     */
    private double calculateAttendanceRate() {
        try {
            // Requête JPQL pour calculer le taux de présence
            String jpql = "SELECT COUNT(t) FROM Training t WHERE t.date < :now";
            Long totalTrainings = em.createQuery(jpql, Long.class)
                .setParameter("now", LocalDateTime.now())
                .getSingleResult();
            
            if (totalTrainings == 0) {
                return 0.0;
            }
            
            // Nombre total de présences attendues (trainings * joueurs)
            long totalPlayers = playerRepository.count();
            long expectedAttendances = totalTrainings * totalPlayers;
            
            if (expectedAttendances == 0) {
                return 0.0;
            }
            
            // Nombre réel de présences
            String attendanceJpql = "SELECT COUNT(a) FROM Training t JOIN t.attendees a WHERE t.date < :now";
            Long actualAttendances = em.createQuery(attendanceJpql, Long.class)
                .setParameter("now", LocalDateTime.now())
                .getSingleResult();
            
            double rate = (actualAttendances * 100.0) / expectedAttendances;
            LOGGER.log(Level.INFO, "Taux de présence calculé : {0}%", String.format("%.1f", rate));
            
            return rate;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Erreur lors du calcul du taux de présence", e);
            return 0.0;
        }
    }
    
    /**
     * Récupère le top 5 des buteurs de la saison
     * 
     * @return DTO contenant la liste des meilleurs buteurs
     */
    private TopScorersDTO getTopScorers() {
        LOGGER.log(Level.INFO, "Récupération du top 5 des buteurs");
        
        try {
            // Requête JPQL pour récupérer les matchs avec résultats
            String jpql = "SELECT m FROM Match m WHERE m.result IS NOT NULL";
            List<Match> playedMatches = em.createQuery(jpql, Match.class)
                .getResultList();
            
            // Compter manuellement les buts par joueur
            java.util.Map<Long, Long> goalsByPlayer = new java.util.HashMap<>();
            
            for (Match match : playedMatches) {
                if (match.getResult() != null && match.getResult().getScorerIds() != null) {
                    for (Long playerId : match.getResult().getScorerIds()) {
                        goalsByPlayer.merge(playerId, 1L, Long::sum);
                    }
                }
            }
            
            // Trier et prendre le top 5
            List<ScorerDTO> scorers = goalsByPlayer.entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .limit(5)
                .map(entry -> {
                    Player player = em.find(Player.class, entry.getKey());
                    if (player != null) {
                        return new ScorerDTO(
                            player.getId(),
                            player.getFirstName() + " " + player.getLastName(),
                            player.getJerseyNumber(),
                            entry.getValue()
                        );
                    }
                    return null;
                })
                .filter(scorer -> scorer != null)
                .collect(Collectors.toList());
            
            LOGGER.log(Level.INFO, "Top buteurs récupérés : {0} joueurs", scorers.size());
            
            return new TopScorersDTO(scorers);
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Erreur lors de la récupération des buteurs", e);
            return new TopScorersDTO(new ArrayList<>());
        }
    }
    
    /**
     * Convertit une entité Match en DTO
     * 
     * @param match Entité à convertir
     * @return DTO correspondant
     */
    private MatchDTO convertToMatchDTO(Match match) {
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
        
        if (match.getResult() != null) {
            MatchResultDTO resultDTO = new MatchResultDTO();
            resultDTO.setGoalsFor(match.getResult().getGoalsFor());
            resultDTO.setGoalsAgainst(match.getResult().getGoalsAgainst());
            resultDTO.setScorerIds(match.getResult().getScorerIds());
            resultDTO.setNotes(match.getResult().getNotes());
            dto.setResult(resultDTO);
        }
        
        if (match.getStarters() != null) {
            java.util.Set<Long> starterIds = match.getStarters().stream()
                .map(Player::getId)
                .collect(Collectors.toSet());
            dto.setStarterIds(starterIds);
        }
        
        if (match.getSubstitutes() != null) {
            java.util.Set<Long> substituteIds = match.getSubstitutes().stream()
                .map(Player::getId)
                .collect(Collectors.toSet());
            dto.setSubstituteIds(substituteIds);
        }
        
        return dto;
    }
    
    /**
     * Convertit une entité Training en DTO
     * 
     * @param training Entité à convertir
     * @return DTO correspondant
     */
    private TrainingDTO convertToTrainingDTO(Training training) {
        TrainingDTO dto = new TrainingDTO();
        dto.setId(training.getId());
        dto.setDate(training.getDate());
        dto.setLocation(training.getLocation());
        dto.setDuration(training.getDuration());
        dto.setType(training.getType());
        dto.setNotes(training.getNotes());
        dto.setCreatedAt(training.getCreatedAt());
        dto.setUpdatedAt(training.getUpdatedAt());
        
        if (training.getAttendees() != null) {
            java.util.Set<Long> attendeeIds = training.getAttendees().stream()
                .map(Player::getId)
                .collect(Collectors.toSet());
            dto.setAttendeeIds(attendeeIds);
        }
        
        return dto;
    }
}
