package com.application_gestion_clinique.repository;

import com.application_gestion_clinique.config.JpaConfig;
import com.application_gestion_clinique.model.Medecin;
import com.application_gestion_clinique.model.RendezVous;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RendezVousRepository {


    public RendezVous save(RendezVous rdv) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            if (rdv.getId() == null) {
                em.persist(rdv);
            } else {
                rdv = em.merge(rdv);
            }
            em.getTransaction().commit();
            return rdv;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<RendezVous> findById(Long id) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return Optional.ofNullable(em.find(RendezVous.class, id));
        } finally {
            em.close();
        }
    }

    // Récupère les RDV du jour
    public List<RendezVous> findByDate(LocalDate date) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            LocalDateTime debut = date.atStartOfDay();
            LocalDateTime fin = date.atTime(23, 59, 59);
            return em.createQuery(
                            "SELECT r FROM RendezVous r WHERE r.dateHeure BETWEEN :debut AND :fin ORDER BY r.dateHeure",
                            RendezVous.class)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // Vérifie si un médecin est déjà occupé à ce créneau (contrainte métier)
    public boolean existeConflitHoraire(Medecin medecin, LocalDateTime dateHeure, Long excludeId) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            String jpql = "SELECT COUNT(r) FROM RendezVous r " +
                    "WHERE r.medecin = :medecin AND r.dateHeure = :dateHeure " +
                    "AND r.statut = 'PROGRAMME'" +
                    (excludeId != null ? " AND r.id != :excludeId" : "");
            var query = em.createQuery(jpql, Long.class)
                    .setParameter("medecin", medecin)
                    .setParameter("dateHeure", dateHeure);
            if (excludeId != null) query.setParameter("excludeId", excludeId);
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public List<RendezVous> findByMedecin(Medecin medecin) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM RendezVous r WHERE r.medecin = :medecin ORDER BY r.dateHeure",
                            RendezVous.class)
                    .setParameter("medecin", medecin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            RendezVous rdv = em.find(RendezVous.class, id);
            if (rdv != null) em.remove(rdv);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
