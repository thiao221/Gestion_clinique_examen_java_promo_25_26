package com.application_gestion_clinique.service;

import com.application_gestion_clinique.model.Patient;
import com.application_gestion_clinique.repository.PatientRepository;

import java.util.List;
import java.util.Optional;

public class PatientService {

    private final PatientRepository patientRepository = new PatientRepository();

    public Patient ajouter(Patient patient) {
        valider(patient);
        return patientRepository.save(patient);
    }

    public Patient modifier(Patient patient) {
        valider(patient);
        return patientRepository.save(patient);
    }

    public void supprimer(Long id) {
        patientRepository.delete(id);
    }

    public Optional<Patient> trouverParId(Long id) {
        return patientRepository.findById(id);
    }

    public List<Patient> tousLesPatients() {
        return patientRepository.findAll();
    }

    public List<Patient> rechercher(String nom) {
        return patientRepository.findByNom(nom);
    }

    private void valider(Patient patient) {
        if (patient.getNom() == null || patient.getNom().isBlank())
            throw new IllegalArgumentException("Le nom est obligatoire.");
        if (patient.getPrenom() == null || patient.getPrenom().isBlank())
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        if (patient.getDateNaissance() == null)
            throw new IllegalArgumentException("La date de naissance est obligatoire.");
    }
}
