package com.football.repository;

import com.football.model.Player;
import com.football.model.Player.Position;
import com.football.config.Transactional;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.inject.Inject;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * Repository (DAO) pour l'entité Player.
 * 
 * Cette classe gère toutes les opérations d'accès aux données pour les joueurs.
 * Utilise l'Entity Manager JPA pour les opérations CRUD et les requêtes personnalisées.
 * 
 * Pattern : Data Access Object (DAO)
 * Transaction : Gérée par l'intercepteur CDI TransactionInterceptor
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
@ApplicationScoped
@Transactional
public class PlayerRepository {

    /**
     * Entity Manager JPA injecté par le conteneur.
     * Gère le cycle de vie des entités et les requêtes.
     */
    @Inject
    private EntityManager entityManager;

    /**
     * Crée et persiste un nouveau joueur dans la base de données.
     * 
     * @param player le joueur à créer
     * @return le joueur créé avec son ID généré
     */
    public Player create(Player player) {
        entityManager.persist(player);
        entityManager.flush(); // Force l'insertion pour générer l'ID
        return player;
    }

    /**
     * Recherche un joueur par son identifiant.
     * 
     * @param id l'identifiant du joueur
     * @return Optional contenant le joueur si trouvé, Optional.empty() sinon
     */
    public Optional<Player> findById(Long id) {
        Player player = entityManager.find(Player.class, id);
        return Optional.ofNullable(player);
    }

    /**
     * Récupère tous les joueurs triés par nom de famille puis prénom.
     * 
     * @return liste de tous les joueurs
     */
    public List<Player> findAll() {
        TypedQuery<Player> query = entityManager.createNamedQuery(
            "Player.findAll", 
            Player.class
        );
        return query.getResultList();
    }

    /**
     * Recherche les joueurs par position.
     * 
     * @param position la position à rechercher
     * @return liste des joueurs ayant cette position
     */
    public List<Player> findByPosition(Position position) {
        TypedQuery<Player> query = entityManager.createNamedQuery(
            "Player.findByPosition", 
            Player.class
        );
        query.setParameter("position", position);
        return query.getResultList();
    }

    /**
     * Recherche un joueur par son numéro de maillot.
     * 
     * @param jerseyNumber le numéro de maillot
     * @return Optional contenant le joueur si trouvé
     */
    public Optional<Player> findByJerseyNumber(Integer jerseyNumber) {
        try {
            TypedQuery<Player> query = entityManager.createNamedQuery(
                "Player.findByJerseyNumber", 
                Player.class
            );
            query.setParameter("jerseyNumber", jerseyNumber);
            Player player = query.getSingleResult();
            return Optional.of(player);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Compte le nombre de joueurs par position.
     * 
     * @param position la position
     * @return le nombre de joueurs ayant cette position
     */
    public Long countByPosition(Position position) {
        TypedQuery<Long> query = entityManager.createNamedQuery(
            "Player.countByPosition", 
            Long.class
        );
        query.setParameter("position", position);
        return query.getSingleResult();
    }

    /**
     * Met à jour un joueur existant.
     * 
     * @param player le joueur à mettre à jour
     * @return le joueur mis à jour
     */
    public Player update(Player player) {
        return entityManager.merge(player);
    }

    /**
     * Supprime un joueur de la base de données.
     * 
     * @param player le joueur à supprimer
     */
    public void delete(Player player) {
        // Si l'entité est détachée, on la rattache d'abord
        if (!entityManager.contains(player)) {
            player = entityManager.merge(player);
        }
        entityManager.remove(player);
    }

    /**
     * Supprime un joueur par son identifiant.
     * 
     * @param id l'identifiant du joueur à supprimer
     * @return true si le joueur a été supprimé, false s'il n'existe pas
     */
    public boolean deleteById(Long id) {
        Optional<Player> player = findById(id);
        if (player.isPresent()) {
            delete(player.get());
            return true;
        }
        return false;
    }

    /**
     * Vérifie si un numéro de maillot est déjà utilisé.
     * 
     * @param jerseyNumber le numéro de maillot
     * @return true si le numéro est utilisé, false sinon
     */
    public boolean isJerseyNumberTaken(Integer jerseyNumber) {
        return findByJerseyNumber(jerseyNumber).isPresent();
    }

    /**
     * Vérifie si un numéro de maillot est utilisé par un autre joueur.
     * 
     * @param jerseyNumber le numéro de maillot
     * @param excludePlayerId l'ID du joueur à exclure de la vérification
     * @return true si le numéro est utilisé par un autre joueur
     */
    public boolean isJerseyNumberTakenByOther(Integer jerseyNumber, Long excludePlayerId) {
        Optional<Player> player = findByJerseyNumber(jerseyNumber);
        return player.isPresent() && !player.get().getId().equals(excludePlayerId);
    }

    /**
     * Compte le nombre total de joueurs.
     * 
     * @return le nombre total de joueurs
     */
    public Long count() {
        TypedQuery<Long> query = entityManager.createQuery(
            "SELECT COUNT(p) FROM Player p", 
            Long.class
        );
        return query.getSingleResult();
    }
}
