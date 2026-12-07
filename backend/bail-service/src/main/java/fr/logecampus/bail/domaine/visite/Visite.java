package fr.logecampus.bail.domaine.visite;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.bail.domaine.commun.AccesRefuseException;

/** Demande de visite gratuite (EF-25, EF-26, RG-04). */
public class Visite {

    private final UUID id;
    private final UUID logementId;
    private final UUID bailleurId;
    private final UUID etudiantId;
    private final String titreLogement;
    private final LocalDate date;
    private final Creneau creneau;
    private EtatVisite etat;
    private LocalDate dateReportee;
    private Creneau creneauReporte;
    private final Instant creeLe;
    private Instant decideLe;
    private final long version;

    public Visite(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, String titreLogement, LocalDate date,
            Creneau creneau, EtatVisite etat, LocalDate dateReportee, Creneau creneauReporte, Instant creeLe,
            Instant decideLe, long version) {
        this.id = Objects.requireNonNull(id);
        this.logementId = Objects.requireNonNull(logementId);
        this.bailleurId = Objects.requireNonNull(bailleurId);
        this.etudiantId = Objects.requireNonNull(etudiantId);
        this.titreLogement = titreLogement;
        this.date = Objects.requireNonNull(date);
        this.creneau = Objects.requireNonNull(creneau);
        this.etat = Objects.requireNonNull(etat);
        this.dateReportee = dateReportee;
        this.creneauReporte = creneauReporte;
        this.creeLe = creeLe;
        this.decideLe = decideLe;
        this.version = version;
    }

    /** EF-25 : date à partir d'aujourd'hui (Africa/Douala), fournie par l'appelant. */
    public static Visite demander(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, String titre,
            LocalDate date, Creneau creneau, LocalDate aujourdhui, Instant maintenant) {
        if (date.isBefore(aujourdhui)) {
            throw new IllegalArgumentException("La date de visite doit être aujourd'hui ou plus tard.");
        }
        return new Visite(id, logementId, bailleurId, etudiantId, titre, date, creneau, EtatVisite.EN_ATTENTE, null,
                null, maintenant, null, 0);
    }

    public void decider(UUID bailleur, DecisionVisite decision, LocalDate nouvelleDate, Creneau nouveauCreneau,
            LocalDate aujourdhui, Instant maintenant) {
        if (!bailleurId.equals(bailleur)) {
            throw new AccesRefuseException("Seul le bailleur de l'annonce décide de la visite.");
        }
        switch (decision) {
            case CONFIRMER -> etat = etat.confirmer();
            case REFUSER -> etat = etat.refuser();
            case REPORTER -> {
                if (nouvelleDate == null || nouveauCreneau == null || nouvelleDate.isBefore(aujourdhui)) {
                    throw new IllegalArgumentException("Un report exige une nouvelle date (à venir) et un créneau.");
                }
                etat = etat.reporter();
                dateReportee = nouvelleDate;
                creneauReporte = nouveauCreneau;
            }
        }
        decideLe = maintenant;
    }

    /** EF-32 : une visite confirmée dont la date est passée ou du jour. */
    public boolean estEffectuee(LocalDate aujourdhui) {
        LocalDate effective = dateReportee != null ? dateReportee : date;
        return etat == EtatVisite.CONFIRMEE && !effective.isAfter(aujourdhui);
    }

    public UUID id() {
        return id;
    }

    public UUID logementId() {
        return logementId;
    }

    public UUID bailleurId() {
        return bailleurId;
    }

    public UUID etudiantId() {
        return etudiantId;
    }

    public String titreLogement() {
        return titreLogement;
    }

    public LocalDate date() {
        return date;
    }

    public Creneau creneau() {
        return creneau;
    }

    public EtatVisite etat() {
        return etat;
    }

    public LocalDate dateReportee() {
        return dateReportee;
    }

    public Creneau creneauReporte() {
        return creneauReporte;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public Instant decideLe() {
        return decideLe;
    }

    public long version() {
        return version;
    }
}
