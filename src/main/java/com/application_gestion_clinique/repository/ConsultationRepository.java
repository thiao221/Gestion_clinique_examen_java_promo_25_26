package com.application_gestion_clinique.repository;

import com.application_gestion_clinique.config.JpaConfig;
import com.application_gestion_clinique.model.Consultation;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class ConsultationRepository {

    public Consultation save(Consultation consultation) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            if (consultation.getId() == null) {
                em.persist(consultation);
            } else {
                consultation = em.merge(consultation);
            }
            em.getTransaction().commit();
            return consultation;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Consultation> findById(Long id) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Consultation.class, id));
        } finally {
            em.close();
        }
    }

    public List<Consultation> findAll() {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT c FROM Consultation c ORDER BY c.dateConsultation DESC", Consultation.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
