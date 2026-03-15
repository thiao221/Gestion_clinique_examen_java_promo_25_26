package com.application_gestion_clinique.model;

import com.application_gestion_clinique.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import javafx.fxml.FXML;
import lombok.Data;

@Entity
@Data
@Table(name = "medecins")
public class Medecin extends Utilisateur{
    @Column(nullable = false)
    private String specialite;

    @Column(unique = true)
    private String numeroOrdre;

    private String telephone;

    // Constructeurs
    public Medecin() {
        super();
        setRole(Role.MEDECIN);
    }

    public Medecin(String nom, String prenom, String email, String motDePasseHash,
                   String specialite, String numeroOrdre, String telephone) {
        super(nom, prenom, email, motDePasseHash, Role.MEDECIN);
        this.specialite = specialite;
        this.numeroOrdre = numeroOrdre;
        this.telephone = telephone;
    }
}
