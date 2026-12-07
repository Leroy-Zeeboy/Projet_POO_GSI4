package fr.logecampus.bail.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import fr.logecampus.bail.domaine.bail.EtatBail;
import fr.logecampus.bail.domaine.bail.NatureEtatDesLieux;
import fr.logecampus.bail.domaine.dossier.DecisionDossier;
import fr.logecampus.bail.domaine.dossier.EtatDossier;
import fr.logecampus.bail.domaine.reservation.EtatReservation;
import fr.logecampus.bail.domaine.reservation.MotifAnnulation;
import fr.logecampus.bail.domaine.visite.Creneau;
import fr.logecampus.bail.domaine.visite.DecisionVisite;
import fr.logecampus.bail.domaine.visite.EtatVisite;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** DTO du contrat openapi.yaml. Aucune coordonnée du bailleur (RG-02). */
final class Dtos {

    private Dtos() {
    }

    record DemandeVisite(@NotNull UUID logementId, @NotNull LocalDate date, @NotNull Creneau creneau) {
    }

    record DemandeDecisionVisite(@NotNull DecisionVisite decision, LocalDate nouvelleDate, Creneau nouveauCreneau) {
    }

    record Visite(UUID id, UUID logementId, String titreLogement, LocalDate date, Creneau creneau, EtatVisite statut,
            LocalDate dateReportee, Creneau creneauReporte) {
    }

    record DemandeDossier(@NotNull UUID logementId,
            @NotNull @Pattern(regexp = "^(237)?6\\d{8}$", message = "Numéro camerounais attendu") String contactEtudiant,
            @NotNull LocalDate dateEntreeSouhaitee, @Size(max = 500) String message) {
    }

    record DemandeDecisionDossier(@NotNull DecisionDossier decision, @Size(max = 500) String motif) {
    }

    record Dossier(UUID id, UUID logementId, String titreLogement, EtatDossier statut, int etape, String motifDecision,
            LocalDate dateEntreeSouhaitee, Instant deposeLe) {
    }

    /** Vue du bailleur de l'annonce (B05) : contact de l'ÉTUDIANT (EF-28). */
    record DossierRecu(UUID id, UUID logementId, String titreLogement, EtatDossier statut, int etape,
            String motifDecision, LocalDate dateEntreeSouhaitee, Instant deposeLe, String nomEtudiant,
            String contactEtudiant, String message) {
    }

    record DemandeReservation(@NotNull UUID logementId) {
    }

    record Reservation(UUID id, UUID logementId, String titreLogement, long cautionFcfa, EtatReservation statut,
            UUID paiementId, Instant expireLe, MotifAnnulation motifAnnulation, Instant creeLe) {
    }

    record DemandeBail(@NotNull UUID dossierId, @NotNull @Min(1) Integer dureeMois, @NotNull LocalDate dateDebut,
            @PositiveOrZero Long penaliteRetardFcfa) {
    }

    record Bail(UUID id, UUID logementId, String titreLogement, long loyerMensuelFcfa, long loyerAnnuelFcfa,
            long cautionFcfa, long penaliteRetardFcfa, int dureeMois, LocalDate dateDebut, EtatBail statut,
            Instant signeEtudiantLe, Instant signeBailleurLe, boolean cautionPayee, LocalDate dateEffetResiliation,
            LocalDate dateSortie) {
    }

    record DemandeSignature(@NotNull UUID otpId, @NotNull @Pattern(regexp = "^\\d{6}$") String code) {
    }

    record DemandeResiliation(LocalDate dateSouhaitee) {
    }

    record DemandeFin(@NotNull LocalDate dateSortie) {
    }

    record EtatDesLieux(UUID id, UUID bailId, NatureEtatDesLieux nature, String observations, long degradationsFcfa,
            Instant realiseLe, List<String> photos) {
    }

    record BailActif(UUID bailId, UUID logementId, UUID bailleurId) {
    }

    record VisiteEffectuee(boolean effectuee) {
    }

    record Statistiques(Map<EtatVisite, Long> visitesParStatut, Map<EtatDossier, Long> dossiersParStatut,
            Map<EtatReservation, Long> reservationsParStatut, Map<EtatBail, Long> bauxParStatut) {
    }
}
