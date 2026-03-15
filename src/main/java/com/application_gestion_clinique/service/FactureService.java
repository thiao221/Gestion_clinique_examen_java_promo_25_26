package com.application_gestion_clinique.service;

import com.application_gestion_clinique.model.Consultation;
import com.application_gestion_clinique.model.Facture;
import com.application_gestion_clinique.model.enums.StatutPaiement;
import com.application_gestion_clinique.repository.FactureRepository;

import java.util.List;

public class FactureService {


    private final FactureRepository factureRepository = new FactureRepository();

    public Facture generer(Consultation consultation, double montant, String modePaiement) {
        Facture facture = new Facture(consultation, montant, modePaiement);
        return factureRepository.save(facture);
    }

    public Facture marquerPayee(Long factureId) {
        Facture facture = factureRepository.findById(factureId)
                .orElseThrow(() -> new IllegalArgumentException("Facture introuvable."));
        facture.setStatutPaiement(StatutPaiement.PAYE);
        return factureRepository.save(facture);
    }

    public List<Facture> historique() {
        return factureRepository.findAll();
    }
}
