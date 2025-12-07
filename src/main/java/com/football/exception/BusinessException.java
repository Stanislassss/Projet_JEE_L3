package com.football.exception;

/**
 * Exception métier levée lors de la violation de règles métier.
 * 
 * Exemples d'utilisation :
 * - Numéro de maillot déjà utilisé
 * - Joueur mineur sans autorisation parentale
 * - Effectif complet
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
public class BusinessException extends RuntimeException {

    private String errorCode;

    /**
     * Constructeur avec message d'erreur.
     * 
     * @param message le message d'erreur
     */
    public BusinessException(String message) {
        super(message);
    }

    /**
     * Constructeur avec message et code d'erreur.
     * 
     * @param message le message d'erreur
     * @param errorCode le code d'erreur
     */
    public BusinessException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * Constructeur avec message et cause.
     * 
     * @param message le message d'erreur
     * @param cause la cause de l'exception
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getErrorCode() {
        return errorCode;
    }
}
