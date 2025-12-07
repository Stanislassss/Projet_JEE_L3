package com.football.security;

import com.football.exception.AuthenticationException;
import com.football.model.User;
import com.football.service.AuthService;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Filtre JAX-RS pour l'authentification JWT.
 * Intercepte toutes les requêtes HTTP et valide le token JWT.
 * Les endpoints /api/auth/* sont publics et ne nécessitent pas d'authentification.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
@Provider
public class AuthFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(AuthFilter.class.getName());
    
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Inject
    private AuthService authService;

    /**
     * Filtre les requêtes entrantes pour vérifier l'authentification.
     * 
     * @param requestContext Le contexte de la requête
     * @throws IOException En cas d'erreur d'I/O
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();
        
        // Exclut les endpoints publics (auth et racine)
        if (isPublicEndpoint(path)) {
            LOGGER.log(Level.FINE, "Endpoint public, pas d'authentification requise: {0}", path);
            return;
        }

        // Récupère le header Authorization
        String authHeader = requestContext.getHeaderString(AUTHORIZATION_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            LOGGER.warning("Token JWT manquant ou malformé");
            abortWithUnauthorized(requestContext, "Token d'authentification manquant");
            return;
        }

        // Extrait le token
        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            // Valide le token et récupère l'utilisateur
            User user = authService.validateToken(token);
            
            // Stocke l'utilisateur dans le contexte de sécurité
            SecurityContext.setCurrentUser(user);
            
            LOGGER.log(Level.FINE, "Utilisateur authentifié: {0}", user.getUsername());
            
        } catch (AuthenticationException e) {
            LOGGER.log(Level.WARNING, "Échec de l'authentification: {0}", e.getMessage());
            abortWithUnauthorized(requestContext, e.getMessage());
        }
    }

    /**
     * Filtre les réponses sortantes pour nettoyer le contexte de sécurité.
     * 
     * @param requestContext Le contexte de la requête
     * @param responseContext Le contexte de la réponse
     * @throws IOException En cas d'erreur d'I/O
     */
    @Override
    public void filter(ContainerRequestContext requestContext, 
                      ContainerResponseContext responseContext) throws IOException {
        // Nettoie le contexte de sécurité après chaque requête
        SecurityContext.clear();
    }

    /**
     * Vérifie si un endpoint est public (ne nécessite pas d'authentification).
     * 
     * @param path Le chemin de l'endpoint
     * @return true si l'endpoint est public, false sinon
     */
    private boolean isPublicEndpoint(String path) {
        return path.startsWith("auth/") || 
               path.equals("") || 
               path.equals("/");
    }

    /**
     * Interrompt la requête avec une réponse 401 Unauthorized.
     * 
     * @param requestContext Le contexte de la requête
     * @param message Le message d'erreur
     */
    private void abortWithUnauthorized(ContainerRequestContext requestContext, String message) {
        requestContext.abortWith(
            Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new ErrorResponse(message))
                    .build()
        );
    }

    /**
     * Classe interne pour les réponses d'erreur
     */
    private static class ErrorResponse {
        private final String error;
        private final long timestamp;

        public ErrorResponse(String error) {
            this.error = error;
            this.timestamp = System.currentTimeMillis();
        }

        public String getError() {
            return error;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }
}
