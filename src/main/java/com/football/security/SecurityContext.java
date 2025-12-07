package com.football.security;

import com.football.model.Role;
import com.football.model.User;

/**
 * Contexte de sécurité pour stocker l'utilisateur authentifié.
 * Utilise ThreadLocal pour isoler les informations par thread/requête.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
public class SecurityContext {

    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();

    /**
     * Constructeur privé pour empêcher l'instanciation
     */
    private SecurityContext() {
        throw new UnsupportedOperationException("Classe utilitaire - ne peut pas être instanciée");
    }

    /**
     * Définit l'utilisateur courant pour la requête actuelle
     * @param user L'utilisateur authentifié
     */
    public static void setCurrentUser(User user) {
        currentUser.set(user);
    }

    /**
     * Récupère l'utilisateur courant de la requête
     * @return L'utilisateur authentifié ou null si non authentifié
     */
    public static User getCurrentUser() {
        return currentUser.get();
    }

    /**
     * Vérifie si un utilisateur est authentifié
     * @return true si un utilisateur est authentifié, false sinon
     */
    public static boolean isAuthenticated() {
        return currentUser.get() != null;
    }

    /**
     * Vérifie si l'utilisateur courant a un rôle spécifique
     * @param role Le rôle à vérifier
     * @return true si l'utilisateur a ce rôle, false sinon
     */
    public static boolean hasRole(Role role) {
        User user = getCurrentUser();
        return user != null && user.getRole() == role;
    }

    /**
     * Nettoie le contexte de sécurité (important pour éviter les fuites mémoire)
     */
    public static void clear() {
        currentUser.remove();
    }
}
