package com.football.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Mapper d'exceptions global pour l'API REST.
 * 
 * Intercepte toutes les exceptions non gérées et les convertit en réponses HTTP
 * appropriées avec des messages d'erreur structurés et compréhensibles.
 * 
 * Format de réponse d'erreur :
 * {
 *   "timestamp": "2024-01-15T10:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Joueur non trouvé avec id : '123'",
 *   "path": "/api/players/123"
 * }
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
@Provider
public class RestExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        // Gestion des exceptions métier personnalisées
        if (exception instanceof ResourceNotFoundException) {
            return handleResourceNotFoundException((ResourceNotFoundException) exception);
        }
        
        if (exception instanceof BusinessException) {
            return handleBusinessException((BusinessException) exception);
        }
        
        if (exception instanceof ConstraintViolationException) {
            return handleConstraintViolationException((ConstraintViolationException) exception);
        }

        // Gestion des exceptions génériques
        return handleGenericException(exception);
    }

    /**
     * Gère les erreurs de ressource non trouvée (404).
     */
    private Response handleResourceNotFoundException(ResourceNotFoundException ex) {
        Map<String, Object> errorResponse = createErrorResponse(
            Response.Status.NOT_FOUND.getStatusCode(),
            "Not Found",
            ex.getMessage()
        );
        return Response.status(Response.Status.NOT_FOUND)
            .entity(errorResponse)
            .build();
    }

    /**
     * Gère les erreurs de règles métier (400).
     */
    private Response handleBusinessException(BusinessException ex) {
        Map<String, Object> errorResponse = createErrorResponse(
            Response.Status.BAD_REQUEST.getStatusCode(),
            "Business Rule Violation",
            ex.getMessage()
        );
        if (ex.getErrorCode() != null) {
            errorResponse.put("errorCode", ex.getErrorCode());
        }
        return Response.status(Response.Status.BAD_REQUEST)
            .entity(errorResponse)
            .build();
    }

    /**
     * Gère les erreurs de validation Bean Validation (400).
     */
    private Response handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, String> violations = ex.getConstraintViolations()
            .stream()
            .collect(Collectors.toMap(
                violation -> violation.getPropertyPath().toString(),
                ConstraintViolation::getMessage
            ));

        Map<String, Object> errorResponse = createErrorResponse(
            Response.Status.BAD_REQUEST.getStatusCode(),
            "Validation Failed",
            "Les données fournies ne respectent pas les contraintes de validation"
        );
        errorResponse.put("violations", violations);

        return Response.status(Response.Status.BAD_REQUEST)
            .entity(errorResponse)
            .build();
    }

    /**
     * Gère les exceptions génériques non prévues (500).
     */
    private Response handleGenericException(Exception ex) {
        Map<String, Object> errorResponse = createErrorResponse(
            Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
            "Internal Server Error",
            "Une erreur interne s'est produite. Veuillez contacter l'administrateur."
        );
        
        // En production, ne pas exposer les détails de l'exception
        // En développement, on peut ajouter le message détaillé
        // errorResponse.put("details", ex.getMessage());
        
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity(errorResponse)
            .build();
    }

    /**
     * Crée une structure de réponse d'erreur standardisée.
     */
    private Map<String, Object> createErrorResponse(int status, String error, String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("status", status);
        errorResponse.put("error", error);
        errorResponse.put("message", message);
        return errorResponse;
    }
}
