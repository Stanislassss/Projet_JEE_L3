package com.football.security;

import jakarta.ws.rs.NameBinding;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation personnalisée pour sécuriser les endpoints REST.
 * 
 * <p>Cette annotation marque les ressources JAX-RS qui nécessitent
 * une authentification JWT. Elle est utilisée en conjonction avec
 * le filtre AuthenticationFilter.</p>
 * 
 * <p>Utilisation :</p>
 * <pre>
 * {@code @Secured}
 * {@code @GET}
 * public Response getSecureData() {
 *     // Code sécurisé accessible à tous les utilisateurs authentifiés
 * }
 * 
 * {@code @Secured({"ADMIN"})}
 * {@code @DELETE}
 * public Response deleteData() {
 *     // Code sécurisé réservé aux administrateurs
 * }
 * </pre>
 * 
 * @author Football Management System
 * @version 1.0
 * @since Phase 2
 * @see AuthenticationFilter
 */
@NameBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Secured {
    /**
     * Rôles autorisés pour accéder à la ressource.
     * Si vide, tous les utilisateurs authentifiés ont accès.
     * 
     * @return Tableau des rôles autorisés (ex: {"ADMIN", "COACH"})
     */
    String[] value() default {};
}
