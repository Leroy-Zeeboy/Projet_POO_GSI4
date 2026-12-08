package com.service.elobo.Modele;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "consultations")
public class Consultation {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID patientId;

    @Column(nullable = false)
    private UUID medecinId;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Column(nullable = false)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutConsultation statut;

    // Constructeur vide obligatoire pour JPA
    protected Consultation() {
    }

    private Consultation(UUID id, UUID patientId, UUID medecinId, LocalDateTime dateHeure, String motif, StatutConsultation statut) {
        this.id = id;
        this.patientId = patientId;
        this.medecinId = medecinId;
        this.dateHeure = dateHeure;
        this.motif = motif;
        this.statut = statut;
    }

    public static Consultation creer(UUID patientId, UUID medecinId, LocalDateTime dateHeure, String motif) {
        if (patientId == null) {
            throw new IllegalArgumentException("L'identifiant du patient est obligatoire");
        }
        if (medecinId == null) {
            throw new IllegalArgumentException("L'identifiant du médecin est obligatoire");
        }
        if (dateHeure == null || dateHeure.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La date de consultation ne peut pas être dans le passé");
        }
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Le motif de la consultation est obligatoire");
        }

        return new Consultation(
                UUID.randomUUID(),
                patientId,
                medecinId,
                dateHeure,
                motif.trim(),
                StatutConsultation.PLANIFIEE
        );
    }

    public UUID getId() { return id; }
    public UUID getPatientId() { return patientId; }
    public UUID getMedecinId() { return medecinId; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public String getMotif() { return motif; }
    public StatutConsultation getStatut() { return statut; }
}
