package com.application_gestion_clinique.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire pour le hashage et la vérification des mots de passe.
 * Utilise BCrypt
 */
public class PasswordUtil {

    private PasswordUtil() {}

    // Hasher un mot de passe
    public static String hasher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt(12));
    }

    // Vérifier un mot de passe contre son hash
    public static boolean verifier(String motDePasse, String hash) {
        return BCrypt.checkpw(motDePasse, hash);
    }
}
