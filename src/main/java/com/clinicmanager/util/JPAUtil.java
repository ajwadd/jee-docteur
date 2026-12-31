package com.clinicmanager.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Utilitaire JPA suivant le pattern "Session per Request" (Open/Close).
 * 
 * L'EntityManager est stocké dans un ThreadLocal, ce qui garantit un seul
 * EntityManager par thread (donc par requête HTTP dans un contexte Servlet).
 * 
 * Le cycle de vie est géré par EntityManagerFilter :
 *   1. Début de requête → openEntityManager()
 *   2. Fin de requête   → closeEntityManager()
 * 
 * Les Repositories accèdent à l'EM courant via getEntityManager().
 * Les Services gèrent les transactions via beginTransaction() / commit() / rollback().
 */
public class JPAUtil {

    private static final String PERSISTENCE_UNIT_NAME = "ClinicPU";
    private static EntityManagerFactory factory;

    private static final ThreadLocal<EntityManager> threadLocalEM = new ThreadLocal<>();

    static {
        try {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
        } catch (Exception e) {
            System.err.println("Erreur d'initialisation de JPA EntityManagerFactory: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Ouvre un nouvel EntityManager et l'associe au thread courant.
     * Appelé par EntityManagerFilter au début de chaque requête HTTP.
     */
    public static void openEntityManager() {
        if (threadLocalEM.get() != null && threadLocalEM.get().isOpen()) {
            return; // Déjà ouvert pour ce thread
        }
        EntityManager em = factory.createEntityManager();
        threadLocalEM.set(em);
    }

    /**
     * Indique si un EntityManager est ouvert pour le thread courant.
     */
    public static boolean hasEntityManager() {
        EntityManager em = threadLocalEM.get();
        return em != null && em.isOpen();
    }

    /**
     * Retourne l'EntityManager associé au thread courant.
     * Ne jamais fermer cet EM dans les Repositories ou Services.
     *
     * @return L'EntityManager courant
     * @throws IllegalStateException si aucun EM n'est ouvert pour ce thread
     */
    public static EntityManager getEntityManager() {
        EntityManager em = threadLocalEM.get();
        if (em == null || !em.isOpen()) {
            throw new IllegalStateException(
                "Aucun EntityManager ouvert pour ce thread. " +
                "Vérifiez que EntityManagerFilter est correctement configuré.");
        }
        return em;
    }

    /**
     * Ferme l'EntityManager du thread courant et le dissocie.
     * Appelé par EntityManagerFilter à la fin de chaque requête HTTP.
     */
    public static void closeEntityManager() {
        EntityManager em = threadLocalEM.get();
        if (em != null) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            if (em.isOpen()) {
                em.close();
            }
            threadLocalEM.remove();
        }
    }

    /**
     * Démarre une transaction sur l'EntityManager courant si présent.
     * Utilisé par la couche Service.
     */
    public static void beginTransaction() {
        if (!hasEntityManager()) return;
        EntityManager em = getEntityManager();
        if (!em.getTransaction().isActive()) {
            em.getTransaction().begin();
        }
    }

    /**
     * Valide (commit) la transaction active si présente.
     * Utilisé par la couche Service.
     */
    public static void commit() {
        if (!hasEntityManager()) return;
        EntityManager em = getEntityManager();
        if (em.getTransaction().isActive()) {
            em.getTransaction().commit();
        }
    }

    /**
     * Annule (rollback) la transaction active si présente.
     * Utilisé par la couche Service en cas d'erreur.
     */
    public static void rollback() {
        if (!hasEntityManager()) return;
        EntityManager em = getEntityManager();
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    /**
     * Ferme l'EntityManagerFactory à l'arrêt de l'application.
     */
    public static void closeFactory() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
