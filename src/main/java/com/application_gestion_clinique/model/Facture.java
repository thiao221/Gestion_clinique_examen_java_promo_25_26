package com.application_gestion_clinique.model;


import com.application_gestion_clinique.model.enums.StatutPaiement;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "factures")
public class Facture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numeroFacture;

    @Column(nullable = false)
    private LocalDateTime dateFacture;

    @Column(nullable = false)
    private double montantTotal;

    private String modePaiement; // ESPECES, CARTE, VIREMENT, ASSURANCE

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaiement statutPaiement = StatutPaiement.NON_PAYE;

    // Relation Consultation (1 facture ↔ 1 consultation)
    @OneToOne
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    // Constructeurs
    public Facture() {}

    public Facture(Consultation consultation, double montantTotal, String modePaiement) {
        this.consultation = consultation;
        this.montantTotal = montantTotal;
        this.modePaiement = modePaiement;
        this.dateFacture = LocalDateTime.now();
        this.statutPaiement = StatutPaiement.NON_PAYE;
        this.numeroFacture = genererNumero();
    }

    // Génère un numéro unique ex: FACT-20250312-001
    private String genererNumero() {
        String date = LocalDateTime.now().toString().substring(0, 10).replace("-", "");
        return "FACT-" + date + "-" + (int)(Math.random() * 1000);
    }
}
