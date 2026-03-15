package com.application_gestion_clinique.repository;

import com.application_gestion_clinique.config.JpaConfig;
import com.application_gestion_clinique.model.Medecin;
import com.application_gestion_clinique.model.Utilisateur;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;
import java.util.Optional;

public class UtilisateurRepository {


    //Save utilisateur
    public Utilisateur save(Utilisateur utilisateur) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            if (utilisateur.getId() == null) {
                em.persist(utilisateur);
            } else {
                utilisateur = em.merge(utilisateur);
            }
            em.getTransaction().commit();
            return utilisateur;
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }


    //Recherche par email
    public Optional<Utilisateur> findByEmail(String email) {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            Utilisateur u = em.createQuery(
                            "SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(u);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }


    //REcherche de la liste des medcin
    public List<Medecin> findAllMedecins() {
        EntityManager em = JpaConfig.getEntityManager();
        try {
            return em.createQuery("SELECT m FROM Medecin m ORDER BY m.nom", Medecin.class) //Requette pour tous les medcin
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
