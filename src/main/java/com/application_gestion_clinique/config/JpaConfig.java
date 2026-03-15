package com.application_gestion_clinique.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Fournit l'EntityManager JPA (point d'accès à la BDD).
 * Singleton : une seule instance pour toute l'application.
 */
public class JpaConfig {

    private static final String PERSISTENCE_UNIT = "cliniquePU";
    private static EntityManagerFactory emf;

    private JpaConfig() {}

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
        }
        return emf;
    }

    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    public static void fermer() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}

