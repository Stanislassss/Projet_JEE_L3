package com.football.util;

import org.mindrot.jbcrypt.BCrypt;
import java.util.logging.Logger;

/**
 * Utilitaire pour le hachage et la vérification des mots de passe.
 * Utilise BCrypt pour un hachage sécurisé avec salt automatique.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
public class PasswordUtil {

    private static final Logger LOGGER = Logger.getLogger(PasswordUtil.class.getName());
    
    /**
     * Facteur de travail pour BCrypt (2^12 iterations)
     * Plus la valeur est élevée, plus le hachage est sécurisé mais lent
     */
    private static final int BCRYPT_LOG_ROUNDS = 12;

    /**
     * Constructeur privé pour empêcher l'instanciation
     */
    private PasswordUtil() {
        throw new UnsupportedOperationException("Classe utilitaire - ne peut pas être instanciée");
    }

    /**
     * Hache un mot de passe en utilisant BCrypt avec génération automatique du salt.
     * 
     * @param plainPassword Le mot de passe en clair à hacher
     * @return Le mot de passe haché
     * @throws IllegalArgumentException si le mot de passe est null ou vide
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide");
        }
        
        LOGGER.fine("Hachage d'un mot de passe");
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_LOG_ROUNDS));
    }

    /**
     * Vérifie qu'un mot de passe en clair correspond à un hash BCrypt.
     * 
     * @param plainPassword Le mot de passe en clair à vérifier
     * @param hashedPassword Le hash BCrypt à comparer
     * @return true si le mot de passe correspond, false sinon
     * @throws IllegalArgumentException si l'un des paramètres est null ou vide
     */
    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide");
        }
        if (hashedPassword == null || hashedPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Le hash ne peut pas être vide");
        }
        
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            LOGGER.warning("Hash invalide lors de la vérification du mot de passe");
            return false;
        }
    }

    /**
     * Valide la force d'un mot de passe selon les critères :
     * - Minimum 8 caractères
     * - Au moins une lettre majuscule
     * - Au moins une lettre minuscule
     * - Au moins un chiffre
     * 
     * @param password Le mot de passe à valider
     * @return true si le mot de passe est assez fort, false sinon
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        
        boolean hasUpperCase = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLowerCase = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        
        return hasUpperCase && hasLowerCase && hasDigit;
    }
}
