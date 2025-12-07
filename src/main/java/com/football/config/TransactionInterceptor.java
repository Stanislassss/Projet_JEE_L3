package com.football.config;

import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Intercepteur CDI pour la gestion automatique des transactions
 * Gère begin, commit et rollback pour toutes les méthodes annotées avec @Transactional
 * 
 * @author Football Management Team
 * @version 1.0
 * @since 2024
 */
@Transactional
@Interceptor
public class TransactionInterceptor {
    
    private static final Logger LOGGER = Logger.getLogger(TransactionInterceptor.class.getName());
    
    @Inject
    private EntityManager em;
    
    /**
     * Intercepte les appels de méthodes pour gérer les transactions
     * 
     * @param context Le contexte d'invocation
     * @return Le résultat de la méthode interceptée
     * @throws Exception Si une erreur survient
     */
    @AroundInvoke
    public Object manageTransaction(InvocationContext context) throws Exception {
        EntityTransaction tx = null;
        boolean isNewTransaction = false;
        
        try {
            tx = em.getTransaction();
            
            // Démarre une nouvelle transaction si aucune n'est active
            if (!tx.isActive()) {
                LOGGER.log(Level.FINE, "Démarrage d'une nouvelle transaction pour {0}", 
                    context.getMethod().getName());
                tx.begin();
                isNewTransaction = true;
            }
            
            // Exécute la méthode
            Object result = context.proceed();
            
            // Commit si c'est notre transaction
            if (isNewTransaction && tx.isActive()) {
                LOGGER.log(Level.FINE, "Commit de la transaction pour {0}", 
                    context.getMethod().getName());
                tx.commit();
            }
            
            return result;
            
        } catch (Exception e) {
            // Rollback en cas d'erreur
            if (isNewTransaction && tx != null && tx.isActive()) {
                LOGGER.log(Level.WARNING, "Rollback de la transaction pour {0}: {1}", 
                    new Object[]{context.getMethod().getName(), e.getMessage()});
                try {
                    tx.rollback();
                } catch (Exception rollbackEx) {
                    LOGGER.log(Level.SEVERE, "Erreur lors du rollback", rollbackEx);
                }
            }
            throw e;
        }
    }
}
