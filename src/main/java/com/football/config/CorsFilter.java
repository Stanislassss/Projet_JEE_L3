package com.football.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filtre CORS (Cross-Origin Resource Sharing) pour autoriser les requêtes cross-origin.
 * 
 * Ce filtre intercepte toutes les requêtes HTTP et ajoute les en-têtes CORS nécessaires
 * pour permettre aux clients (frontend) hébergés sur d'autres domaines d'accéder à l'API.
 * 
 * <p>Configuration dans web.xml :
 * <pre>
 * &lt;filter&gt;
 *     &lt;filter-name&gt;CorsFilter&lt;/filter-name&gt;
 *     &lt;filter-class&gt;com.football.config.CorsFilter&lt;/filter-class&gt;
 * &lt;/filter&gt;
 * &lt;filter-mapping&gt;
 *     &lt;filter-name&gt;CorsFilter&lt;/filter-name&gt;
 *     &lt;url-pattern&gt;/api/*&lt;/url-pattern&gt;
 * &lt;/filter-mapping&gt;
 * </pre>
 * 
 * @author Football Management Team
 * @version 1.0.0
 * @since 2024
 * 
 * @see jakarta.servlet.Filter
 */
public class CorsFilter implements Filter {

    /**
     * Initialisation du filtre.
     * Appelé une seule fois au démarrage de l'application.
     * 
     * @param filterConfig Configuration du filtre
     * @throws ServletException En cas d'erreur d'initialisation
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialisation si nécessaire (lecture de paramètres, etc.)
    }

    /**
     * Traitement des requêtes HTTP pour ajouter les en-têtes CORS.
     * 
     * Cette méthode est appelée pour chaque requête HTTP interceptée par le filtre.
     * Elle ajoute les en-têtes CORS nécessaires à la réponse.
     * 
     * @param request  Requête HTTP entrante
     * @param response Réponse HTTP sortante
     * @param chain    Chaîne de filtres
     * @throws IOException      En cas d'erreur I/O
     * @throws ServletException En cas d'erreur de traitement
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // ========================================
        // Configuration des en-têtes CORS
        // ========================================
        
        // Autoriser toutes les origines (À RESTREINDRE EN PRODUCTION)
        // En production, remplacer "*" par l'URL exacte du frontend
        httpResponse.setHeader("Access-Control-Allow-Origin", "*");
        
        // Méthodes HTTP autorisées
        httpResponse.setHeader("Access-Control-Allow-Methods", 
                "GET, POST, PUT, DELETE, OPTIONS, PATCH");
        
        // En-têtes autorisés dans les requêtes
        httpResponse.setHeader("Access-Control-Allow-Headers", 
                "Origin, Content-Type, Accept, Authorization, X-Requested-With");
        
        // En-têtes exposés dans les réponses (accessibles au client)
        httpResponse.setHeader("Access-Control-Expose-Headers", 
                "Authorization, Content-Disposition");
        
        // Durée de cache pour les requêtes preflight (OPTIONS) : 1 heure
        httpResponse.setHeader("Access-Control-Max-Age", "3600");
        
        // Autoriser l'envoi de credentials (cookies, authentification HTTP)
        // NOTE: Si activé, Access-Control-Allow-Origin ne peut pas être "*"
        // httpResponse.setHeader("Access-Control-Allow-Credentials", "true");

        // ========================================
        // Gestion des requêtes preflight OPTIONS
        // ========================================
        
        // Les navigateurs envoient une requête OPTIONS avant les requêtes "complexes"
        // pour vérifier les autorisations CORS
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return; // Terminer ici pour les requêtes preflight
        }

        // Continuer la chaîne de filtres pour les autres requêtes
        chain.doFilter(request, response);
    }

    /**
     * Nettoyage des ressources lors de la destruction du filtre.
     * Appelé une seule fois à l'arrêt de l'application.
     */
    @Override
    public void destroy() {
        // Libération des ressources si nécessaire
    }
}
