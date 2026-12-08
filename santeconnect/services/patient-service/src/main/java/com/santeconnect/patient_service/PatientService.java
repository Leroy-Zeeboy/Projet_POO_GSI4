package com.santeconnect.patient_service;

import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class PatientService {

    private final PatientRepository repository;

    public PatientService(PatientRepository repository) {
        this.repository = repository;
    }

    public Patient enregistrer(Patient patient) {
        if (repository.existsByNomAndPrenomAndDateNaissance(
                patient.getNom(), patient.getPrenom(), patient.getDateNaissance())) {
            throw new PatientDejaExistantException(
                    "Un patient avec le même nom, prénom et date de naissance existe déjà");
        }
        patient.setIdentifiantSante(genererIdentifiant());
        return repository.save(patient);
    }

    public Patient accorderConsentement(Long patientId, TypeConsentement type) {
        Patient patient = repository.findById(patientId)
                .orElseThrow(() -> new NoSuchElementException("Patient introuvable : " + patientId));
        patient.getConsentements().add(type);
        return repository.save(patient);
    }

    private String genererIdentifiant() {
        return "SC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
