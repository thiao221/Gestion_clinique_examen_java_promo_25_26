package com.application_gestion_clinique.repository;

import com.application_gestion_clinique.config.JpaConfig;
import com.application_gestion_clinique.model.Patient;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class PatientRepository {

    //save patient

    public Patient save(Patient patient){
        EntityManager em = JpaConfig.getEntityManager();
        try{
            em.getTransaction().begin();
            if(patient.getId() == null){
                em.persist(patient);
            }else{
                em.merge(patient);
            }
            em.getTransaction().commit();
            return patient;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }

    }


        //Recherche par id
    public Optional<Patient> findById(Long id) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Patient.class, id));
        } finally {
            em.close();
        }
    }

    //Recher tous
    public List<Patient> findAll() {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Patient p ORDER BY p.nom", Patient.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }


    //Recherche par nom
    public List<Patient> findByNom(String nom) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            TypedQuery<Patient> query = em.createQuery(
                    "SELECT p FROM Patient p WHERE LOWER(p.nom) LIKE LOWER(:nom) OR LOWER(p.prenom) LIKE LOWER(:nom)",
                    Patient.class
            );
            query.setParameter("nom", "%" + nom + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    //Supprimer
    public void delete(Long id) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            Patient patient = em.find(Patient.class, id);
            if (patient != null) em.remove(patient);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
