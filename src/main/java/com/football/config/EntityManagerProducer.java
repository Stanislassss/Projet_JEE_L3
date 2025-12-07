package com.football.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.annotation.PreDestroy;

/**
 * Producteur CDI pour l'EntityManager
 * Gère la création et la destruction de l'EntityManager pour chaque requête
 * 
 * @author Football Management Team
 * @version 1.0
 */
@ApplicationScoped
public class EntityManagerProducer {
    
    /**
     * Factory EntityManager (singleton pour toute l'application)
     */
    private EntityManagerFactory entityManagerFactory;
    
    /**
     * Initialise l'EntityManagerFactory au démarrage de l'application
     */
    public EntityManagerProducer() {
        this.entityManagerFactory = Persistence.createEntityManagerFactory("FootballPU");
        System.out.println("[DEBUG] EntityManagerFactory créé avec succès");
    }
    
    /**
     * Produit un EntityManager pour chaque requête HTTP
     * Scope RequestScoped = un nouvel EntityManager par requête
     * 
     * @return EntityManager pour la requête courante
     */
    @Produces
    @RequestScoped
    public EntityManager createEntityManager() {
        EntityManager em = entityManagerFactory.createEntityManager();
        System.out.println("[DEBUG] EntityManager créé pour la requête");
        return em;
    }
    
    /**
     * Ferme proprement l'EntityManager à la fin de chaque requête
     * 
     * @param entityManager EntityManager à fermer
     */
    public void closeEntityManager(@Disposes EntityManager entityManager) {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
            System.out.println("[DEBUG] EntityManager fermé");
        }
    }
    
    /**
     * Ferme l'EntityManagerFactory à l'arrêt de l'application
     */
    @PreDestroy
    public void cleanup() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
            System.out.println("[DEBUG] EntityManagerFactory fermé");
        }
    }
}
