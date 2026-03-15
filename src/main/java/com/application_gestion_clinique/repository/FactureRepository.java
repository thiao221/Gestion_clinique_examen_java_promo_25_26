package com.application_gestion_clinique.repository;

import com.application_gestion_clinique.config.JpaConfig;
import com.application_gestion_clinique.model.Facture;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class FactureRepository {

    public Facture save(Facture facture) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            if (facture.getId() == null) {
                em.persist(facture);
            } else {
                facture = em.merge(facture);
            }
            em.getTransaction().commit();
            return facture;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Facture> findById(Long id) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Facture.class, id));
        } finally {
            em.close();
        }
    }

    public List<Facture> findAll() {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT f FROM Facture f ORDER BY f.dateFacture DESC", Facture.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
