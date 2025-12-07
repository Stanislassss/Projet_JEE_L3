package com.football.repository;

import com.football.model.Match;
import com.football.config.Transactional;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.inject.Inject;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Repository pour la gestion de la persistance des matchs.
 * 
 * <p>Cette classe utilise Jakarta Persistence (JPA) pour effectuer
 * les opérations CRUD sur l'entité Match.</p>
 * 
 * <p>Scope : ApplicationScoped (singleton géré par CDI)</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
@ApplicationScoped
@Transactional
public class MatchRepository {

    private static final Logger LOGGER = Logger.getLogger(MatchRepository.class.getName());

    @Inject
    private EntityManager entityManager;

    /**
     * Persiste un nouveau match dans la base de données.
     * 
     * @param match le match à créer
     * @return le match persisté avec son ID généré
     */
    public Match create(Match match) {
        LOGGER.info("Création d'un nouveau match : " + match);
        entityManager.persist(match);
        entityManager.flush();
        return match;
    }

    /**
     * Met à jour un match existant.
     * 
     * @param match le match à mettre à jour
     * @return le match mis à jour
     */
    public Match update(Match match) {
        LOGGER.info("Mise à jour du match ID : " + match.getId());
        return entityManager.merge(match);
    }

    /**
     * Supprime un match de la base de données.
     * 
     * @param match le match à supprimer
     */
    public void delete(Match match) {
        LOGGER.info("Suppression du match ID : " + match.getId());
        if (!entityManager.contains(match)) {
            match = entityManager.merge(match);
        }
        entityManager.remove(match);
    }

    /**
     * Recherche un match par son identifiant.
     * 
     * @param id l'identifiant du match
     * @return Optional contenant le match s'il existe
     */
    public Optional<Match> findById(Long id) {
        LOGGER.info("Recherche du match ID : " + id);
        Match match = entityManager.find(Match.class, id);
        return Optional.ofNullable(match);
    }

    /**
     * Récupère tous les matchs.
     * 
     * @return liste de tous les matchs, triée par date décroissante
     */
    public List<Match> findAll() {
        LOGGER.info("Récupération de tous les matchs");
        TypedQuery<Match> query = entityManager.createNamedQuery("Match.findAll", Match.class);
        return query.getResultList();
    }

    /**
     * Récupère les matchs à venir.
     * 
     * @return liste des matchs futurs, triée par date croissante
     */
    public List<Match> findUpcoming() {
        LOGGER.info("Récupération des matchs à venir");
        TypedQuery<Match> query = entityManager.createNamedQuery("Match.findUpcoming", Match.class);
        return query.getResultList();
    }

    /**
     * Récupère les N prochains matchs à venir.
     * 
     * @param limit nombre maximum de matchs à retourner
     * @return liste des prochains matchs, triée par date croissante
     */
    public List<Match> findUpcoming(int limit) {
        LOGGER.info("Récupération des " + limit + " prochains matchs");
        TypedQuery<Match> query = entityManager.createNamedQuery("Match.findUpcoming", Match.class);
        query.setMaxResults(limit);
        return query.getResultList();
    }

    /**
     * Récupère les matchs passés.
     * 
     * @return liste des matchs passés, triée par date décroissante
     */
    public List<Match> findPast() {
        LOGGER.info("Récupération des matchs passés");
        TypedQuery<Match> query = entityManager.createNamedQuery("Match.findPast", Match.class);
        return query.getResultList();
    }

    /**
     * Recherche les matchs par compétition.
     * 
     * @param competition nom de la compétition
     * @return liste des matchs de la compétition
     */
    public List<Match> findByCompetition(String competition) {
        LOGGER.info("Recherche des matchs pour la compétition : " + competition);
        TypedQuery<Match> query = entityManager.createNamedQuery("Match.findByCompetition", Match.class);
        query.setParameter("competition", competition);
        return query.getResultList();
    }

    /**
     * Recherche les matchs dans une plage de dates.
     * 
     * @param startDate date de début
     * @param endDate date de fin
     * @return liste des matchs dans la plage
     */
    public List<Match> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        LOGGER.info("Recherche des matchs entre " + startDate + " et " + endDate);
        TypedQuery<Match> query = entityManager.createNamedQuery("Match.findByDateRange", Match.class);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        return query.getResultList();
    }

    /**
     * Compte le nombre total de matchs.
     * 
     * @return nombre total de matchs
     */
    public long count() {
        LOGGER.info("Comptage du nombre total de matchs");
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(m) FROM Match m", Long.class
        );
        return query.getSingleResult();
    }

    /**
     * Compte le nombre de matchs avec résultat (passés).
     * 
     * @return nombre de matchs avec résultat
     */
    public long countWithResults() {
        LOGGER.info("Comptage des matchs avec résultat");
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(m) FROM Match m WHERE m.result IS NOT NULL", Long.class
        );
        return query.getSingleResult();
    }
}
