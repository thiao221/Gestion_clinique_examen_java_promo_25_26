package com.application_gestion_clinique.service;

import com.application_gestion_clinique.model.Medecin;
import com.application_gestion_clinique.model.Patient;
import com.application_gestion_clinique.model.RendezVous;
import com.application_gestion_clinique.model.enums.StatutRendezVous;
import com.application_gestion_clinique.repository.RendezVousRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RendezVousService {


    private final RendezVousRepository rendezVousRepository = new RendezVousRepository();

    public RendezVous planifier(LocalDateTime dateHeure, String motif, Patient patient, Medecin medecin) {
        // Contrainte métier : un médecin ne peut pas avoir 2 RDV au même horaire
        if (rendezVousRepository.existeConflitHoraire(medecin, dateHeure, null)) {
            throw new IllegalStateException("Le médecin a déjà un rendez-vous à ce créneau.");
        }
        RendezVous rdv = new RendezVous(dateHeure, motif, patient, medecin);
        return rendezVousRepository.save(rdv);
    }

    public RendezVous modifier(RendezVous rdv, LocalDateTime nouvelleDateHeure) {
        if (rendezVousRepository.existeConflitHoraire(rdv.getMedecin(), nouvelleDateHeure, rdv.getId())) {
            throw new IllegalStateException("Le médecin a déjà un rendez-vous à ce créneau.");
        }
        rdv.setDateHeure(nouvelleDateHeure);
        return rendezVousRepository.save(rdv);
    }

    public void annuler(Long id) {
        Optional<RendezVous> opt = rendezVousRepository.findById(id);
        opt.ifPresent(rdv -> {
            rdv.setStatut(StatutRendezVous.ANNULE);
            rendezVousRepository.save(rdv);
        });
    }

    public List<RendezVous> rdvDuJour() {
        return rendezVousRepository.findByDate(LocalDate.now());
    }

    public List<RendezVous> rdvParMedecin(Medecin medecin) {
        return rendezVousRepository.findByMedecin(medecin);
    }
}
