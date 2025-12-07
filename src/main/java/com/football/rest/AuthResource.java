package com.football.rest;

import com.football.dto.LoginRequest;
import com.football.dto.LoginResponse;
import com.football.dto.RegisterRequest;
import com.football.exception.AuthenticationException;
import com.football.service.AuthService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Ressource REST pour l'authentification.
 * Gère les endpoints de login et d'inscription.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final Logger LOGGER = Logger.getLogger(AuthResource.class.getName());

    @Inject
    private AuthService authService;

    /**
     * Endpoint de connexion.
     * 
     * @param loginRequest Les identifiants de connexion
     * @return Response contenant le token JWT et les informations utilisateur
     */
    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.login(loginRequest);
            return Response.ok(response).build();
        } catch (AuthenticationException e) {
            LOGGER.log(Level.WARNING, "Échec de connexion: {0}", e.getMessage());
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la connexion", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erreur interne du serveur"))
                    .build();
        }
    }

    /**
     * Endpoint d'inscription.
     * 
     * @param registerRequest Les informations d'inscription
     * @return Response contenant le token JWT et les informations utilisateur
     */
    @POST
    @Path("/register")
    public Response register(@Valid RegisterRequest registerRequest) {
        try {
            LoginResponse response = authService.register(registerRequest);
            return Response.status(Response.Status.CREATED)
                    .entity(response)
                    .build();
        } catch (AuthenticationException e) {
            LOGGER.log(Level.WARNING, "Échec d'inscription: {0}", e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'inscription", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Erreur interne du serveur"))
                    .build();
        }
    }

    /**
     * Endpoint de vérification du statut (pour tester l'authentification).
     * 
     * @return Response avec message de succès
     */
    @GET
    @Path("/status")
    public Response status() {
        return Response.ok(new SuccessResponse("Authentifié avec succès")).build();
    }

    /**
     * Classe pour les réponses d'erreur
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

    /**
     * Classe pour les réponses de succès
     */
    private static class SuccessResponse {
        private final String message;
        private final long timestamp;

        public SuccessResponse(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        public String getMessage() {
            return message;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }
}
