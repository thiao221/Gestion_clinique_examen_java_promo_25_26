package com.application_gestion_clinique.service;

import com.application_gestion_clinique.model.Consultation;
import com.application_gestion_clinique.model.RendezVous;
import com.application_gestion_clinique.model.enums.StatutRendezVous;
import com.application_gestion_clinique.repository.ConsultationRepository;
import com.application_gestion_clinique.repository.RendezVousRepository;

import java.util.List;

public class ConsultationService {


    private final ConsultationRepository consultationRepository = new ConsultationRepository();
    private final RendezVousRepository rendezVousRepository = new RendezVousRepository();

    public Consultation enregistrer(RendezVous rdv, String diagnostic,
                                    String observations, String prescription) {
        // Crée la consultation
        Consultation consultation = new Consultation(rdv, diagnostic, observations, prescription);
        Consultation saved = consultationRepository.save(consultation);

        // Met à jour le statut du RDV  TERMINÉ
        rdv.setStatut(StatutRendezVous.TERMINE);
        rendezVousRepository.save(rdv);

        return saved;
    }

    public List<Consultation> toutesLesConsultations() {
        return consultationRepository.findAll();
    }
}
