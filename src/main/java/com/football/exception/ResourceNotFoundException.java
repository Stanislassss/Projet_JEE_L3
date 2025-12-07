package com.football.exception;

/**
 * Exception levée lorsqu'une ressource demandée n'est pas trouvée.
 * 
 * Utilisée dans les services et repositories pour indiquer qu'une entité
 * avec l'identifiant spécifié n'existe pas dans la base de données.
 * 
 * @author Football Management System
 * @version 1.0
 * @since 2024-01
 */
public class ResourceNotFoundException extends RuntimeException {

    private String resourceName;
    private String fieldName;
    private Object fieldValue;

    /**
     * Constructeur avec message personnalisé.
     * 
     * @param message le message d'erreur
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructeur avec détails de la ressource.
     * 
     * @param resourceName le nom de la ressource (ex: "Player")
     * @param fieldName le nom du champ (ex: "id")
     * @param fieldValue la valeur du champ (ex: 123)
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s non trouvé avec %s : '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public String getResourceName() {
        return resourceName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getFieldValue() {
        return fieldValue;
    }
}
