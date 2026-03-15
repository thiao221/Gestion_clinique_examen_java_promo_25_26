package com.application_gestion_clinique.model;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "consultations")
public class Consultation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateConsultation;

    @Column(columnDefinition = "TEXT")
    private String diagnostic;

    @Column(columnDefinition = "TEXT")
    private String observations;

    @Column(columnDefinition = "TEXT")
    private String prescription;

    // Relation RendezVous (1 consultation ↔ 1 RDV)
    @OneToOne
    @JoinColumn(name = "rendez_vous_id", nullable = false)
    private RendezVous rendezVous;

    // Relation Patient
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // Relation Médecin
    @ManyToOne
    @JoinColumn(name = "medecin_id", nullable = false)
    private Medecin medecin;

    // Constructeurs
    public Consultation() {}

    public Consultation(RendezVous rendezVous, String diagnostic,
                        String observations, String prescription) {
        this.rendezVous = rendezVous;
        this.patient = rendezVous.getPatient();
        this.medecin = rendezVous.getMedecin();
        this.dateConsultation = LocalDateTime.now();
        this.diagnostic = diagnostic;
        this.observations = observations;
        this.prescription = prescription;
    }
}
