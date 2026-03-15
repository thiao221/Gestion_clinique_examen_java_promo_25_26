package com.application_gestion_clinique.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.Period;

@Entity
@Data
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private LocalDate dateNaissance;

    @Column(nullable = false)
    private String sexe; // "M" ou "F"

    private String telephone;
    private String adresse;
    private String groupeSanguin;

    @Column(columnDefinition = "TEXT")
    private String antecedentsMedicaux;

    // Constructeurs
    public Patient() {}

    public Patient(String nom, String prenom, LocalDate dateNaissance, String sexe,
                   String telephone, String adresse, String groupeSanguin, String antecedentsMedicaux) {
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.sexe = sexe;
        this.telephone = telephone;
        this.adresse = adresse;
        this.groupeSanguin = groupeSanguin;
        this.antecedentsMedicaux = antecedentsMedicaux;
    }

    // Méthode utilitaire
    public int getAge() {
        return Period.between(this.dateNaissance, LocalDate.now()).getYears();
    }
}
