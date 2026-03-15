package com.application_gestion_clinique.model;

import com.application_gestion_clinique.model.enums.StatutRendezVous;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "rendez_vous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutRendezVous statut = StatutRendezVous.PROGRAMME;

    // Relation Patient
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // Relation Médecin
    @ManyToOne
    @JoinColumn(name = "medecin_id", nullable = false)
    private Medecin medecin;

    // Constructeurs
    public RendezVous() {}

    public RendezVous(LocalDateTime dateHeure, String motif, Patient patient, Medecin medecin) {
        this.dateHeure = dateHeure;
        this.motif = motif;
        this.patient = patient;
        this.medecin = medecin;
        this.statut = StatutRendezVous.PROGRAMME;
    }
}
