package fr.logecampus.bail.application;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonInclude;

import fr.logecampus.bail.domaine.reservation.MotifAnnulation;

/** Payloads publiés par bail-service (documentation/evenements.md). Aucun téléphone (RG-02). */
public final class Evenements {

    private Evenements() {
    }

    public record VisiteDemandee(UUID visiteId, UUID logementId, LocalDate date, String creneau, UUID etudiantId,
            UUID bailleurId) {
    }

    public record VisiteDecidee(UUID visiteId, String decision, UUID logementId, UUID etudiantId, UUID bailleurId) {
    }

    public record DossierDepose(UUID dossierId, UUID logementId, UUID etudiantId, UUID bailleurId) {
    }

    public record DossierDecide(UUID dossierId, String decision, UUID logementId, UUID etudiantId, UUID bailleurId) {
    }

    public record ChambreReservee(UUID reservationId, UUID logementId, UUID etudiantId) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ReservationAnnulee(UUID reservationId, UUID logementId, UUID etudiantId, MotifAnnulation motif,
            UUID paiementId) {
    }

    public record BailSigne(UUID bailId, UUID logementId, UUID etudiantId, UUID bailleurId, long loyerMensuelFcfa,
            long cautionFcfa, LocalDate dateDebut, int dureeMois, long penaliteRetardFcfa) {
    }

    public record BailTermine(UUID bailId, long degradationsFcfa, LocalDate dateSortie) {
    }
}
