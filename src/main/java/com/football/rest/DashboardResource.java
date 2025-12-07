package com.football.rest;

import com.football.dto.DashboardDTO;
import com.football.security.Secured;
import com.football.service.DashboardService;

import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * API REST pour le tableau de bord
 * 
 * <p>Fournit un endpoint unique pour récupérer toutes les données
 * nécessaires à l'affichage du dashboard principal de l'application.</p>
 * 
 * <p><strong>Endpoints disponibles :</strong></p>
 * <ul>
 *   <li>GET /api/dashboard - Récupère toutes les données du tableau de bord</li>
 * </ul>
 * 
 * <p><strong>Sécurité :</strong> Tous les utilisateurs authentifiés peuvent accéder au dashboard</p>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 6
 */
@Path("/dashboard")
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource {
    
    private static final Logger LOGGER = Logger.getLogger(DashboardResource.class.getName());
    
    @Inject
    private DashboardService dashboardService;
    
    /**
     * Récupère toutes les données du tableau de bord
     * 
     * <p><strong>Données retournées :</strong></p>
     * <ul>
     *   <li>Prochain match planifié avec composition</li>
     *   <li>Prochain entraînement planifié</li>
     *   <li>Statistiques de l'équipe (joueurs, bilan matchs, buts)</li>
     *   <li>Top 5 des buteurs de la saison</li>
     * </ul>
     * 
     * @return Response contenant le DashboardDTO avec toutes les informations
     * 
     * <p><strong>Exemples de réponse :</strong></p>
     * <pre>
     * GET /api/dashboard
     * 
     * 200 OK
     * {
     *   "nextMatch": {
     *     "id": 10,
     *     "homeTeam": "FC Exemple",
     *     "opponent": "AS Rival",
     *     "matchDate": "2024-12-15T15:00:00",
     *     "location": "Stade Municipal"
     *   },
     *   "nextTraining": {
     *     "id": 8,
     *     "type": "TACTICAL",
     *     "trainingDate": "2024-12-10T18:00:00",
     *     "location": "Centre d'entraînement"
     *   },
     *   "teamStatistics": {
     *     "totalPlayers": 20,
     *     "totalMatches": 5,
     *     "wins": 3,
     *     "draws": 1,
     *     "losses": 1,
     *     "goalsScored": 12,
     *     "goalsConceded": 7,
     *     "trainingAttendanceRate": 85.5
     *   },
     *   "topScorers": {
     *     "scorers": [
     *       {
     *         "playerId": 15,
     *         "playerName": "Mohamed Salah",
     *         "jerseyNumber": 11,
     *         "goalsCount": 5
     *       },
     *       {
     *         "playerId": 17,
     *         "playerName": "Robert Lewandowski",
     *         "jerseyNumber": 9,
     *         "goalsCount": 4
     *       }
     *     ]
     *   }
     * }
     * </pre>
     */
    @GET
    @Secured
    @PermitAll
    public Response getDashboard() {
        LOGGER.log(Level.INFO, "Requête GET /api/dashboard - Récupération des données du tableau de bord");
        
        try {
            DashboardDTO dashboard = dashboardService.getDashboardData();
            
            LOGGER.log(Level.INFO, "Dashboard récupéré avec succès");
            return Response.ok(dashboard).build();
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la récupération du dashboard", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity("{\"error\": \"Erreur lors de la génération du tableau de bord\"}")
                          .build();
        }
    }
}
