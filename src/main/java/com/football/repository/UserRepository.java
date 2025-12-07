package com.football.repository;

import com.football.model.User;
import com.football.config.Transactional;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Repository pour la gestion des opérations CRUD sur les utilisateurs.
 * Utilise JPA pour l'accès aux données.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
@ApplicationScoped
@Transactional
public class UserRepository {

    private static final Logger LOGGER = Logger.getLogger(UserRepository.class.getName());

    @Inject
    private EntityManager entityManager;

    /**
     * Crée un nouvel utilisateur
     * @param user L'utilisateur à créer
     * @return L'utilisateur créé avec son ID généré
     */
    public User create(User user) {
        LOGGER.log(Level.INFO, "Création d'un nouvel utilisateur: {0}", user.getUsername());
        entityManager.persist(user);
        entityManager.flush();
        return user;
    }

    /**
     * Recherche un utilisateur par son ID
     * @param id L'identifiant de l'utilisateur
     * @return Optional contenant l'utilisateur si trouvé
     */
    public Optional<User> findById(Long id) {
        User user = entityManager.find(User.class, id);
        return Optional.ofNullable(user);
    }

    /**
     * Recherche un utilisateur par son nom d'utilisateur
     * @param username Le nom d'utilisateur
     * @return Optional contenant l'utilisateur si trouvé
     */
    public Optional<User> findByUsername(String username) {
        LOGGER.log(Level.INFO, "[DEBUG] Recherche utilisateur par username: {0}", username);
        
        try {
            // Vérifie la connexion à la base
            LOGGER.log(Level.INFO, "[DEBUG] EntityManager actif: {0}", entityManager != null);
            LOGGER.log(Level.INFO, "[DEBUG] EntityManager ouvert: {0}", entityManager.isOpen());
            
            // Compte le nombre total d'utilisateurs pour vérifier la connexion DB
            Long totalUsers = entityManager.createQuery("SELECT COUNT(u) FROM User u", Long.class)
                    .getSingleResult();
            LOGGER.log(Level.INFO, "[DEBUG] Nombre total d'utilisateurs dans la DB: {0}", totalUsers);
            
            // Exécute la requête nommée
            LOGGER.log(Level.INFO, "[DEBUG] Exécution de la NamedQuery User.findByUsername");
            User user = entityManager.createNamedQuery("User.findByUsername", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
            
            LOGGER.log(Level.INFO, "[DEBUG] Utilisateur trouvé: ID={0}, Username={1}, Email={2}", 
                    new Object[]{user.getId(), user.getUsername(), user.getEmail()});
            
            return Optional.of(user);
        } catch (NoResultException e) {
            LOGGER.log(Level.WARNING, "[DEBUG] NoResultException: Aucun utilisateur trouvé pour username: {0}", username);
            
            // Liste tous les usernames existants pour débogage
            try {
                List<String> allUsernames = entityManager.createQuery("SELECT u.username FROM User u", String.class)
                        .getResultList();
                LOGGER.log(Level.INFO, "[DEBUG] Usernames existants dans la DB: {0}", allUsernames);
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "[DEBUG] Erreur lors de la récupération des usernames: {0}", ex.getMessage());
            }
            
            return Optional.empty();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "[DEBUG] Exception inattendue lors de la recherche: {0}", e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    /**
     * Recherche un utilisateur par son email
     * @param email L'adresse email
     * @return Optional contenant l'utilisateur si trouvé
     */
    public Optional<User> findByEmail(String email) {
        try {
            User user = entityManager.createNamedQuery("User.findByEmail", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(user);
        } catch (NoResultException e) {
            LOGGER.log(Level.FINE, "Utilisateur non trouvé avec l'email: {0}", email);
            return Optional.empty();
        }
    }

    /**
     * Retourne tous les utilisateurs
     * @return Liste de tous les utilisateurs
     */
    public List<User> findAll() {
        return entityManager.createNamedQuery("User.findAll", User.class)
                .getResultList();
    }

    /**
     * Met à jour un utilisateur existant
     * @param user L'utilisateur à mettre à jour
     * @return L'utilisateur mis à jour
     */
    public User update(User user) {
        LOGGER.log(Level.INFO, "Mise à jour de l'utilisateur: {0}", user.getUsername());
        return entityManager.merge(user);
    }

    /**
     * Supprime un utilisateur
     * @param id L'identifiant de l'utilisateur à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean delete(Long id) {
        Optional<User> user = findById(id);
        if (user.isPresent()) {
            entityManager.remove(user.get());
            LOGGER.log(Level.INFO, "Utilisateur supprimé: {0}", id);
            return true;
        }
        return false;
    }

    /**
     * Vérifie si un nom d'utilisateur existe déjà
     * @param username Le nom d'utilisateur à vérifier
     * @return true si le nom existe, false sinon
     */
    public boolean existsByUsername(String username) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                .setParameter("username", username)
                .getSingleResult();
        return count > 0;
    }

    /**
     * Vérifie si un email existe déjà
     * @param email L'email à vérifier
     * @return true si l'email existe, false sinon
     */
    public boolean existsByEmail(String email) {
        Long count = entityManager.createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.email = :email", Long.class)
                .setParameter("email", email)
                .getSingleResult();
        return count > 0;
    }
}
