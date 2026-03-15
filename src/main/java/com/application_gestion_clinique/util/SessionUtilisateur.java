package com.application_gestion_clinique.util;

import com.application_gestion_clinique.model.Utilisateur;
import com.application_gestion_clinique.model.enums.Role;

/**
 * Gestion de la session utilisateur connecté.
 */
public class SessionUtilisateur {

    private static Utilisateur utilisateurCourant = null;

    // Empêche l'instanciation
    private SessionUtilisateur() {}

    public static void ouvrirSession(Utilisateur utilisateur) {
        utilisateurCourant = utilisateur;
    }

    public static void fermerSession() {
        utilisateurCourant = null;
    }

    public static Utilisateur getUtilisateurCourant() {
        return utilisateurCourant;
    }

    public static boolean isConnecte() {
        return utilisateurCourant != null;
    }

    public static Role getRole() {
        if (utilisateurCourant == null) return null;
        return utilisateurCourant.getRole();
    }

    public static boolean isAdmin() {
        return getRole() == Role.ADMIN;
    }

    public static boolean isMedecin() {
        return getRole() == Role.MEDECIN;
    }

    public static boolean isReceptionniste() {
        return getRole() == Role.RECEPTIONNISTE;
    }
}