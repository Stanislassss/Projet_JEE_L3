package com.football.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Configuration de l'application JAX-RS (Jakarta RESTful Web Services).
 * 
 * Cette classe active JAX-RS et définit le chemin de base pour toutes les ressources REST.
 * Toutes les ressources annotées avec @Path seront automatiquement découvertes et enregistrées.
 * 
 * @author Football Management Team
 * @version 1.0.0
 * @since 2024
 * 
 * @see jakarta.ws.rs.core.Application
 * @see jakarta.ws.rs.ApplicationPath
 */
@ApplicationPath("/api")
public class JaxRsApplication extends Application {
    
    /**
     * Constructeur par défaut.
     * 
     * JAX-RS scanne automatiquement toutes les classes annotées avec @Path
     * dans le classpath et les enregistre comme ressources REST.
     */
    public JaxRsApplication() {
        super();
    }
    
    /**
     * Retourne l'ensemble des classes de ressources REST.
     * 
     * Cette méthode peut être surchargée pour enregistrer manuellement des ressources,
     * mais par défaut, JAX-RS utilise la découverte automatique.
     * 
     * @return Set de classes de ressources (null pour discovery automatique)
     */
    // @Override
    // public Set<Class<?>> getClasses() {
    //     Set<Class<?>> resources = new HashSet<>();
    //     // Enregistrer manuellement des ressources si nécessaire
    //     // resources.add(PlayerResource.class);
    //     // resources.add(AuthResource.class);
    //     return resources;
    // }
    
    /**
     * Retourne l'ensemble des singletons (instances) de ressources REST.
     * 
     * Utilisé pour injecter des dépendances manuellement si nécessaire.
     * 
     * @return Set d'instances de ressources
     */
    // @Override
    // public Set<Object> getSingletons() {
    //     Set<Object> singletons = new HashSet<>();
    //     // Ajouter des providers personnalisés (ExceptionMappers, Filters, etc.)
    //     // singletons.add(new CorsFilter());
    //     return singletons;
    // }
}
