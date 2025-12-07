package com.football.repository;

import com.football.model.Training;
import com.football.model.TrainingType;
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
 * Repository pour la gestion de la persistance des entraînements.
 * 
 * <p>Cette classe fournit les opérations CRUD et les requêtes personnalisées
 * pour l'entité Training.</p>
 * 
 * <p>Utilise l'EntityManager JPA pour interagir avec la base de données.</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01-01
 */
@ApplicationScoped
@Transactional
public class TrainingRepository {

    private static final Logger LOGGER = Logger.getLogger(TrainingRepository.class.getName());

    @Inject
    private EntityManager em;

    /**
     * Crée un nouvel entraînement en base de données.
     * 
     * @param training L'entraînement à créer
     * @return L'entraînement créé avec son ID généré
     */
    public Training create(Training training) {
        LOGGER.info("Création d'un nouvel entraînement: " + training);
        em.persist(training);
        em.flush(); // Force l'insertion et génère l'ID
        return training;
    }

    /**
     * Met à jour un entraînement existant.
     * 
     * @param training L'entraînement à mettre à jour
     * @return L'entraînement mis à jour
     */
    public Training update(Training training) {
        LOGGER.info("Mise à jour de l'entraînement ID: " + training.getId());
        return em.merge(training);
    }

    /**
     * Recherche un entraînement par son identifiant.
     * 
     * @param id L'identifiant de l'entraînement
     * @return Optional contenant l'entraînement si trouvé, vide sinon
     */
    public Optional<Training> findById(Long id) {
        LOGGER.fine("Recherche de l'entraînement ID: " + id);
        Training training = em.find(Training.class, id);
        return Optional.ofNullable(training);
    }

    /**
     * Récupère tous les entraînements (ordre décroissant par date).
     * 
     * @return Liste de tous les entraînements
     */
    public List<Training> findAll() {
        LOGGER.fine("Récupération de tous les entraînements");
        return em.createNamedQuery("Training.findAll", Training.class)
                .getResultList();
    }

    /**
     * Récupère les entraînements à venir (date >= maintenant).
     * 
     * @return Liste des entraînements futurs
     */
    public List<Training> findUpcoming() {
        LOGGER.fine("Récupération des entraînements à venir");
        return em.createNamedQuery("Training.findUpcoming", Training.class)
                .getResultList();
    }

    /**
     * Récupère les N prochains entraînements à venir.
     * 
     * @param limit nombre maximum d'entraînements à retourner
     * @return Liste des prochains entraînements
     */
    public List<Training> findUpcoming(int limit) {
        LOGGER.fine("Récupération des " + limit + " prochains entraînements");
        return em.createNamedQuery("Training.findUpcoming", Training.class)
                .setMaxResults(limit)
                .getResultList();
    }

    /**
     * Récupère les entraînements dans une plage de dates.
     * 
     * @param startDate Date de début
     * @param endDate Date de fin
     * @return Liste des entraînements dans la plage
     */
    public List<Training> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        LOGGER.fine("Recherche des entraînements entre " + startDate + " et " + endDate);
        return em.createNamedQuery("Training.findByDateRange", Training.class)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }

    /**
     * Récupère les entraînements par type.
     * 
     * @param type Type d'entraînement
     * @return Liste des entraînements du type spécifié
     */
    public List<Training> findByType(TrainingType type) {
        LOGGER.fine("Recherche des entraînements de type: " + type);
        return em.createNamedQuery("Training.findByType", Training.class)
                .setParameter("type", type)
                .getResultList();
    }

    /**
     * Récupère les entraînements avec pagination.
     * 
     * @param page Numéro de page (commence à 0)
     * @param size Taille de la page
     * @return Liste des entraînements paginés
     */
    public List<Training> findAllPaginated(int page, int size) {
        LOGGER.fine("Récupération des entraînements - page: " + page + ", taille: " + size);
        TypedQuery<Training> query = em.createNamedQuery("Training.findAll", Training.class);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        return query.getResultList();
    }

    /**
     * Compte le nombre total d'entraînements.
     * 
     * @return Nombre d'entraînements
     */
    public long count() {
        LOGGER.fine("Comptage du nombre total d'entraînements");
        return em.createQuery("SELECT COUNT(t) FROM Training t", Long.class)
                .getSingleResult();
    }

    /**
     * Supprime un entraînement.
     * 
     * @param id L'identifiant de l'entraînement à supprimer
     * @return true si supprimé, false si non trouvé
     */
    public boolean delete(Long id) {
        LOGGER.info("Suppression de l'entraînement ID: " + id);
        Optional<Training> training = findById(id);
        if (training.isPresent()) {
            Training managedTraining = em.merge(training.get());
            // Nettoyer la relation ManyToMany
            managedTraining.clearAttendees();
            em.remove(managedTraining);
            return true;
        }
        return false;
    }

    /**
     * Vérifie si un entraînement existe.
     * 
     * @param id L'identifiant de l'entraînement
     * @return true si existe, false sinon
     */
    public boolean exists(Long id) {
        LOGGER.fine("Vérification de l'existence de l'entraînement ID: " + id);
        Long count = em.createQuery(
                "SELECT COUNT(t) FROM Training t WHERE t.id = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
        return count > 0;
    }
}
