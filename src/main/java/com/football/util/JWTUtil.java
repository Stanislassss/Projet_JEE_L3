package com.football.util;

import com.football.model.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utilitaire pour la génération et validation des tokens JWT (JSON Web Token).
 * Utilise la bibliothèque JJWT pour une gestion sécurisée des tokens.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024
 */
public class JWTUtil {

    private static final Logger LOGGER = Logger.getLogger(JWTUtil.class.getName());

    /**
     * Clé secrète pour signer les JWT (minimum 256 bits pour HS256)
     * En production, cette clé doit être stockée dans une variable d'environnement
     */
    private static final String SECRET_KEY = "FootballManagementSecretKeyForJWTTokenGeneration2024!@#$%^&*()";
    
    /**
     * Durée de validité du token en millisecondes (24 heures)
     */
    private static final long JWT_EXPIRATION = 86400000L; // 24h

    /**
     * Clé secrète HMAC-SHA256 générée à partir de SECRET_KEY
     */
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    /**
     * Constructeur privé pour empêcher l'instanciation
     */
    private JWTUtil() {
        throw new UnsupportedOperationException("Classe utilitaire - ne peut pas être instanciée");
    }

    /**
     * Génère un token JWT pour un utilisateur authentifié.
     * 
     * @param userId L'identifiant de l'utilisateur
     * @param username Le nom d'utilisateur
     * @param role Le rôle de l'utilisateur
     * @return Le token JWT signé
     */
    public static String generateToken(Long userId, String username, Role role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + JWT_EXPIRATION);

        String token = Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("role", role.name())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(KEY)
                .compact();

        LOGGER.log(Level.INFO, "Token JWT généré pour l'utilisateur: {0}", username);
        return token;
    }

    /**
     * Extrait le nom d'utilisateur (subject) du token JWT.
     * 
     * @param token Le token JWT
     * @return Le nom d'utilisateur
     * @throws JwtException si le token est invalide
     */
    public static String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.getSubject();
    }

    /**
     * Extrait l'ID utilisateur du token JWT.
     * 
     * @param token Le token JWT
     * @return L'ID de l'utilisateur
     * @throws JwtException si le token est invalide
     */
    public static Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * Extrait le rôle de l'utilisateur du token JWT.
     * 
     * @param token Le token JWT
     * @return Le rôle de l'utilisateur
     * @throws JwtException si le token est invalide
     */
    public static Role getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        String roleName = claims.get("role", String.class);
        return Role.valueOf(roleName);
    }

    /**
     * Valide un token JWT.
     * Vérifie la signature, l'expiration et l'intégrité du token.
     * 
     * @param token Le token JWT à valider
     * @return true si le token est valide, false sinon
     */
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            LOGGER.fine("Token JWT valide");
            return true;
        } catch (SignatureException ex) {
            LOGGER.warning("Signature JWT invalide");
        } catch (MalformedJwtException ex) {
            LOGGER.warning("Token JWT malformé");
        } catch (ExpiredJwtException ex) {
            LOGGER.warning("Token JWT expiré");
        } catch (UnsupportedJwtException ex) {
            LOGGER.warning("Token JWT non supporté");
        } catch (IllegalArgumentException ex) {
            LOGGER.warning("Claims JWT vides");
        }
        return false;
    }

    /**
     * Parse et vérifie un token JWT.
     * 
     * @param token Le token JWT à parser
     * @return Les claims extraits du token
     * @throws JwtException si le token est invalide ou expiré
     */
    private static Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Vérifie si un token JWT est expiré.
     * 
     * @param token Le token JWT
     * @return true si le token est expiré, false sinon
     */
    public static boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
}
