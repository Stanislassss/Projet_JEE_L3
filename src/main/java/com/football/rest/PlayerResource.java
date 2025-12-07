package com.football.rest;

import com.football.dto.PlayerDTO;
import com.football.model.Player.Position;
import com.football.service.PlayerService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Ressource REST pour la gestion des joueurs.
 * 
 * Point d'entrée de l'API REST pour toutes les opérations sur les joueurs.
 * Expose les endpoints suivants :
 * 
 * - GET    /api/players           : Liste tous les joueurs
 * - GET    /api/players/{id}      : Récupère un joueur par ID
 * - GET    /api/players/position/{position} : Filtre par position
 * - POST   /api/players           : Crée un nouveau joueur
 * - PUT    /api/players/{id}      : Met à jour un joueur
 * - DELETE /api/players/{id}      : Supprime un joueur
 * - GET    /api/players/count     : Compte tous les joueurs
 * - GET    /api/players/jersey/{number}/available : Vérifie disponibilité numéro
 * 
 * Sécurité : Endpoints protégés par AuthFilter (JWT requis)
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PlayerResource {

    @Inject
    private PlayerService playerService;

    /**
     * Liste tous les joueurs.
     * 
     * @return Response 200 OK avec la liste des joueurs
     */
    @GET
    public Response getAllPlayers() {
        List<PlayerDTO> players = playerService.getAllPlayers();
        return Response.ok(players).build();
    }

    /**
     * Récupère un joueur par son identifiant.
     * 
     * @param id l'identifiant du joueur
     * @return Response 200 OK avec le joueur, ou 404 NOT FOUND
     */
    @GET
    @Path("/{id}")
    public Response getPlayerById(@PathParam("id") Long id) {
        PlayerDTO player = playerService.getPlayerById(id);
        return Response.ok(player).build();
    }

    /**
     * Filtre les joueurs par position.
     * 
     * Positions valides : GOALKEEPER, DEFENDER, MIDFIELDER, FORWARD
     * 
     * @param position la position recherchée
     * @return Response 200 OK avec la liste des joueurs de cette position
     */
    @GET
    @Path("/position/{position}")
    public Response getPlayersByPosition(@PathParam("position") String position) {
        try {
            Position pos = Position.valueOf(position.toUpperCase());
            List<PlayerDTO> players = playerService.getPlayersByPosition(pos);
            return Response.ok(players).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity("Position invalide. Valeurs possibles : GOALKEEPER, DEFENDER, MIDFIELDER, FORWARD")
                .build();
        }
    }

    /**
     * Crée un nouveau joueur.
     * 
     * @param playerDTO les données du joueur à créer
     * @return Response 201 CREATED avec le joueur créé
     */
    @POST
    public Response createPlayer(@Valid PlayerDTO playerDTO) {
        PlayerDTO createdPlayer = playerService.createPlayer(playerDTO);
        return Response.status(Response.Status.CREATED)
            .entity(createdPlayer)
            .build();
    }

    /**
     * Met à jour un joueur existant.
     * 
     * @param id l'identifiant du joueur à modifier
     * @param playerDTO les nouvelles données du joueur
     * @return Response 200 OK avec le joueur mis à jour, ou 404 NOT FOUND
     */
    @PUT
    @Path("/{id}")
    public Response updatePlayer(@PathParam("id") Long id, @Valid PlayerDTO playerDTO) {
        PlayerDTO updatedPlayer = playerService.updatePlayer(id, playerDTO);
        return Response.ok(updatedPlayer).build();
    }

    /**
     * Supprime un joueur.
     * 
     * @param id l'identifiant du joueur à supprimer
     * @return Response 204 NO CONTENT si supprimé, ou 404 NOT FOUND
     */
    @DELETE
    @Path("/{id}")
    public Response deletePlayer(@PathParam("id") Long id) {
        playerService.deletePlayer(id);
        return Response.noContent().build();
    }

    /**
     * Compte le nombre total de joueurs.
     * 
     * @return Response 200 OK avec le nombre de joueurs
     */
    @GET
    @Path("/count")
    public Response countPlayers() {
        Long count = playerService.countAllPlayers();
        return Response.ok()
            .entity("{\"count\":" + count + "}")
            .build();
    }

    /**
     * Vérifie si un numéro de maillot est disponible.
     * 
     * @param jerseyNumber le numéro à vérifier
     * @return Response 200 OK avec {available: true/false}
     */
    @GET
    @Path("/jersey/{number}/available")
    public Response checkJerseyNumber(@PathParam("number") Integer jerseyNumber) {
        boolean available = playerService.isJerseyNumberAvailable(jerseyNumber);
        return Response.ok()
            .entity("{\"available\":" + available + "}")
            .build();
    }
}
