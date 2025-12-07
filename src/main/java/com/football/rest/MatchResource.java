package com.football.rest;

import com.football.dto.*;
import com.football.security.Secured;
import com.football.service.MatchService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.util.List;
import java.util.logging.Logger;

/**
 * Ressource REST pour la gestion des matchs.
 * 
 * <p>Endpoints disponibles :</p>
 * <ul>
 *   <li>GET /api/matches - Liste tous les matchs</li>
 *   <li>GET /api/matches/upcoming - Liste les matchs à venir</li>
 *   <li>GET /api/matches/past - Liste les matchs passés</li>
 *   <li>GET /api/matches/{id} - Détails d'un match</li>
 *   <li>POST /api/matches - Crée un nouveau match (ADMIN/COACH)</li>
 *   <li>PUT /api/matches/{id} - Modifie un match (ADMIN/COACH)</li>
 *   <li>DELETE /api/matches/{id} - Supprime un match (ADMIN)</li>
 *   <li>PUT /api/matches/{id}/lineup - Définit la composition (COACH)</li>
 *   <li>PUT /api/matches/{id}/result - Enregistre le résultat (COACH)</li>
 * </ul>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 5
 */
@Path("/matches")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MatchResource {

    private static final Logger LOGGER = Logger.getLogger(MatchResource.class.getName());

    @Inject
    private MatchService matchService;

    @Context
    private UriInfo uriInfo;

    /**
     * Récupère tous les matchs.
     * 
     * @return Response avec la liste des matchs
     */
    @GET
    @Secured({"ADMIN", "COACH", "PLAYER"})
    public Response getAllMatches() {
        LOGGER.info("GET /api/matches - Récupération de tous les matchs");
        
        List<MatchDTO> matches = matchService.getAllMatches();
        
        return Response.ok(matches).build();
    }

    /**
     * Récupère les matchs à venir.
     * 
     * @return Response avec la liste des matchs futurs
     */
    @GET
    @Path("/upcoming")
    @Secured({"ADMIN", "COACH", "PLAYER"})
    public Response getUpcomingMatches() {
        LOGGER.info("GET /api/matches/upcoming - Récupération des matchs à venir");
        
        List<MatchDTO> matches = matchService.getUpcomingMatches();
        
        return Response.ok(matches).build();
    }

    /**
     * Récupère les matchs passés.
     * 
     * @return Response avec la liste des matchs passés
     */
    @GET
    @Path("/past")
    @Secured({"ADMIN", "COACH", "PLAYER"})
    public Response getPastMatches() {
        LOGGER.info("GET /api/matches/past - Récupération des matchs passés");
        
        List<MatchDTO> matches = matchService.getPastMatches();
        
        return Response.ok(matches).build();
    }

    /**
     * Récupère un match par son ID.
     * 
     * @param id l'identifiant du match
     * @return Response avec le match
     */
    @GET
    @Path("/{id}")
    @Secured({"ADMIN", "COACH", "PLAYER"})
    public Response getMatchById(@PathParam("id") Long id) {
        LOGGER.info("GET /api/matches/" + id);
        
        MatchDTO match = matchService.getMatchById(id);
        
        return Response.ok(match).build();
    }

    /**
     * Recherche les matchs par compétition.
     * 
     * @param competition nom de la compétition
     * @return Response avec la liste des matchs
     */
    @GET
    @Path("/competition/{competition}")
    @Secured({"ADMIN", "COACH", "PLAYER"})
    public Response getMatchesByCompetition(@PathParam("competition") String competition) {
        LOGGER.info("GET /api/matches/competition/" + competition);
        
        List<MatchDTO> matches = matchService.getMatchesByCompetition(competition);
        
        return Response.ok(matches).build();
    }

    /**
     * Crée un nouveau match.
     * 
     * @param dto les données du match
     * @return Response avec le match créé (201)
     */
    @POST
    @Secured({"ADMIN", "COACH"})
    public Response createMatch(@Valid MatchDTO dto) {
        LOGGER.info("POST /api/matches - Création d'un match contre " + dto.getOpponent());
        
        MatchDTO created = matchService.createMatch(dto);
        
        UriBuilder uriBuilder = uriInfo.getAbsolutePathBuilder();
        uriBuilder.path(String.valueOf(created.getId()));
        
        return Response.created(uriBuilder.build())
            .entity(created)
            .build();
    }

    /**
     * Met à jour un match existant.
     * 
     * @param id l'identifiant du match
     * @param dto les nouvelles données
     * @return Response avec le match mis à jour
     */
    @PUT
    @Path("/{id}")
    @Secured({"ADMIN", "COACH"})
    public Response updateMatch(@PathParam("id") Long id, @Valid MatchDTO dto) {
        LOGGER.info("PUT /api/matches/" + id);
        
        MatchDTO updated = matchService.updateMatch(id, dto);
        
        return Response.ok(updated).build();
    }

    /**
     * Supprime un match.
     * 
     * @param id l'identifiant du match
     * @return Response 204 (No Content)
     */
    @DELETE
    @Path("/{id}")
    @Secured({"ADMIN"})
    public Response deleteMatch(@PathParam("id") Long id) {
        LOGGER.info("DELETE /api/matches/" + id);
        
        matchService.deleteMatch(id);
        
        return Response.noContent().build();
    }

    /**
     * Définit la composition de l'équipe pour un match.
     * 
     * @param id l'identifiant du match
     * @param lineupRequest la composition
     * @return Response avec le match mis à jour
     */
    @PUT
    @Path("/{id}/lineup")
    @Secured({"ADMIN", "COACH"})
    public Response setLineup(@PathParam("id") Long id, @Valid LineupRequest lineupRequest) {
        LOGGER.info("PUT /api/matches/" + id + "/lineup");
        
        MatchDTO updated = matchService.setLineup(id, lineupRequest);
        
        return Response.ok(updated).build();
    }

    /**
     * Enregistre le résultat d'un match.
     * 
     * @param id l'identifiant du match
     * @param resultDTO le résultat
     * @return Response avec le match mis à jour
     */
    @PUT
    @Path("/{id}/result")
    @Secured({"ADMIN", "COACH"})
    public Response setResult(@PathParam("id") Long id, @Valid MatchResultDTO resultDTO) {
        LOGGER.info("PUT /api/matches/" + id + "/result");
        
        MatchDTO updated = matchService.setResult(id, resultDTO);
        
        return Response.ok(updated).build();
    }
}
