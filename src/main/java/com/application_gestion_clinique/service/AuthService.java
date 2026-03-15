package com.application_gestion_clinique.service;

import com.application_gestion_clinique.model.Utilisateur;
import com.application_gestion_clinique.repository.UtilisateurRepository;
import com.application_gestion_clinique.util.PasswordUtil;
import com.application_gestion_clinique.util.SessionUtilisateur;
import java.util.Optional;

public class AuthService {

    private final UtilisateurRepository utilisateurRepository = new UtilisateurRepository();

    public boolean connecter(String email, String motDePasse) {
        System.out.println("Tentative connexion : " + email);

        Optional<Utilisateur> opt = utilisateurRepository.findByEmail(email);

        if (opt.isEmpty()) {
            System.out.println("Email introuvable en BDD");
            return false;
        }

        Utilisateur utilisateur = opt.get();

        // TEMPORAIRE : comparaison directe sans BCrypt
        if (!motDePasse.equals(utilisateur.getMotDePasseHash())) {
            System.out.println("Mot de passe incorrect");
            return false;
        }

        SessionUtilisateur.ouvrirSession(utilisateur);
        System.out.println("Connecté !");
        return true;
    }
}