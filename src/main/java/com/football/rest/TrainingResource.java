package com.football.rest;

import com.football.dto.AttendanceRequest;
import com.football.dto.TrainingDTO;
import com.football.model.TrainingType;
import com.football.security.Secured;
import com.football.service.TrainingService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * Ressource REST pour la gestion des entraînements.
 * 
 * <p>Expose les endpoints HTTP pour les opérations CRUD sur les entraînements:</p>
 * <ul>
 *   <li>GET /api/trainings - Liste tous les entraînements</li>
 *   <li>GET /api/trainings/upcoming - Liste les entraînements à venir</li>
 *   <li>GET /api/trainings/{id} - Récupère un entraînement</li>
 *   <li>POST /api/trainings - Crée un entraînement</li>
 *   <li>PUT /api/trainings/{id} - Met à jour un entraînement</li>
 *   <li>POST /api/trainings/{id}/attendance - Marque les présences</li>
 *   <li>DELETE /api/trainings/{id} - Supprime un entraînement</li>
 * </ul>
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01-01
 */
@Path("/trainings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TrainingResource {

    private static final Logger LOGGER = Logger.getLogger(TrainingResource.class.getName());

    @Inject
    private TrainingService trainingService;

    /**
     * Récupère tous les entraînements ou filtre par type.
     * 
     * GET /api/trainings
     * GET /api/trainings?type=PHYSICAL
     * 
     * @param type Type d'entraînement (optionnel)
     * @return Liste des entraînements (200 OK)
     */
    @GET
    @Secured
    public Response getAllTrainings(@QueryParam("type") String type) {
        LOGGER.info("GET /api/trainings - type: " + type);
        
        List<TrainingDTO> trainings;
        if (type != null && !type.isEmpty()) {
            try {
                TrainingType trainingType = TrainingType.valueOf(type.toUpperCase());
                trainings = trainingService.getTrainingsByType(trainingType);
            } catch (IllegalArgumentException e) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ErrorResponse("Type d'entraînement invalide: " + type))
                        .build();
            }
        } else {
            trainings = trainingService.getAllTrainings();
        }

        return Response.ok(trainings).build();
    }

    /**
     * Récupère les entraînements à venir.
     * 
     * GET /api/trainings/upcoming
     * 
     * @return Liste des entraînements futurs (200 OK)
     */
    @GET
    @Path("/upcoming")
    @Secured
    public Response getUpcomingTrainings() {
        LOGGER.info("GET /api/trainings/upcoming");
        List<TrainingDTO> trainings = trainingService.getUpcomingTrainings();
        return Response.ok(trainings).build();
    }

    /**
     * Récupère un entraînement par son ID.
     * 
     * GET /api/trainings/{id}
     * 
     * @param id ID de l'entraînement
     * @return Entraînement trouvé (200 OK) ou 404 NOT FOUND
     */
    @GET
    @Path("/{id}")
    @Secured
    public Response getTrainingById(@PathParam("id") Long id) {
        LOGGER.info("GET /api/trainings/" + id);
        TrainingDTO training = trainingService.getTrainingById(id);
        return Response.ok(training).build();
    }

    /**
     * Crée un nouvel entraînement.
     * 
     * POST /api/trainings
     * 
     * Rôles autorisés: ADMIN, COACH
     * 
     * @param dto Données de l'entraînement (validées)
     * @return Entraînement créé (201 CREATED)
     */
    @POST
    @Secured({"ADMIN", "COACH"})
    public Response createTraining(@Valid TrainingDTO dto) {
        LOGGER.info("POST /api/trainings - " + dto);
        TrainingDTO created = trainingService.createTraining(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    /**
     * Met à jour un entraînement existant.
     * 
     * PUT /api/trainings/{id}
     * 
     * Rôles autorisés: ADMIN, COACH
     * 
     * @param id ID de l'entraînement
     * @param dto Nouvelles données (validées)
     * @return Entraînement mis à jour (200 OK) ou 404 NOT FOUND
     */
    @PUT
    @Path("/{id}")
    @Secured({"ADMIN", "COACH"})
    public Response updateTraining(@PathParam("id") Long id, @Valid TrainingDTO dto) {
        LOGGER.info("PUT /api/trainings/" + id);
        TrainingDTO updated = trainingService.updateTraining(id, dto);
        return Response.ok(updated).build();
    }

    /**
     * Marque la présence des joueurs à un entraînement.
     * 
     * POST /api/trainings/{id}/attendance
     * 
     * Rôles autorisés: ADMIN, COACH
     * 
     * @param id ID de l'entraînement
     * @param request Liste des IDs des joueurs présents
     * @return Entraînement mis à jour (200 OK) ou 404 NOT FOUND
     */
    @POST
    @Path("/{id}/attendance")
    @Secured({"ADMIN", "COACH"})
    public Response markAttendance(@PathParam("id") Long id, @Valid AttendanceRequest request) {
        LOGGER.info("POST /api/trainings/" + id + "/attendance - " + request);
        TrainingDTO updated = trainingService.markAttendance(id, request);
        return Response.ok(updated).build();
    }

    /**
     * Supprime un entraînement.
     * 
     * DELETE /api/trainings/{id}
     * 
     * Rôles autorisés: ADMIN
     * 
     * @param id ID de l'entraînement à supprimer
     * @return 204 NO CONTENT si supprimé, 404 NOT FOUND sinon
     */
    @DELETE
    @Path("/{id}")
    @Secured({"ADMIN"})
    public Response deleteTraining(@PathParam("id") Long id) {
        LOGGER.info("DELETE /api/trainings/" + id);
        trainingService.deleteTraining(id);
        return Response.noContent().build();
    }

    /**
     * Classe interne pour les messages d'erreur.
     */
    private static class ErrorResponse {
        private String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }
    }
}
