package com.football.exception;

/**
 * Exception levée lors d'erreurs d'authentification.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
public class AuthenticationException extends RuntimeException {

    /**
     * Constructeur avec message
     * @param message Le message d'erreur
     */
    public AuthenticationException(String message) {
        super(message);
    }

    /**
     * Constructeur avec message et cause
     * @param message Le message d'erreur
     * @param cause La cause de l'exception
     */
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
