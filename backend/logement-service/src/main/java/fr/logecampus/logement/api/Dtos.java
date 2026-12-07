package fr.logecampus.logement.api;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import fr.logecampus.logement.domaine.annonce.Campus;
import fr.logecampus.logement.domaine.annonce.Equipement;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.annonce.TypeLogement;
import fr.logecampus.logement.domaine.moderation.ActionAuditee;
import fr.logecampus.logement.domaine.moderation.StatutSignalement;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** DTO du contrat openapi.yaml. RG-02 : aucune coordonnée du bailleur. Montants en FCFA entiers. */
final class Dtos {

    private Dtos() {
    }

    /** EF-16 : 1 à 50 annonces par lot. */
    record DemandeLoyersEnLot(@NotNull @Size(min = 1, max = 50) List<@NotNull @jakarta.validation.Valid LoyerAnnonce> loyers) {
    }

    record LoyerAnnonce(@NotNull UUID logementId, @NotNull @Min(1000) Long loyerMensuelFcfa) {
    }

    record DemandeLogement(
            @NotBlank @Size(min = 3, max = 120) String titre,
            @NotNull TypeLogement type,
            @NotNull Campus campus,
            @NotBlank @Size(max = 255) String adresse,
            @NotNull @Min(0) Integer distanceMinutes,
            @Min(1) Integer nombrePieces,
            @NotNull @Min(1000) Long loyerMensuelFcfa,
            @Min(1) Long cautionFcfa,
            @Min(1) Integer placesTotal,
            Boolean visiteDisponible,
            Set<Equipement> equipements,
            @DecimalMin("-90") @DecimalMax("90") Double latitude,
            @DecimalMin("-180") @DecimalMax("180") Double longitude) {
    }

    record PhotoDto(UUID id, int ordre, String url, String urlVignette) {
    }

    record ResumeAnnonce(UUID id, String titre, TypeLogement type, Campus campus, int distanceMinutes,
            long loyerMensuelFcfa, long loyerAnnuelFcfa, EtatAnnonce statut, boolean verifie, boolean visiteDisponible,
            int placesRestantes, String vignette) {
    }

    record LogementDetail(UUID id, String titre, TypeLogement type, Campus campus, int distanceMinutes,
            long loyerMensuelFcfa, long loyerAnnuelFcfa, EtatAnnonce statut, boolean verifie, boolean visiteDisponible,
            int placesRestantes, String vignette, String adresse, int nombrePieces, Long cautionFcfa,
            boolean reservationEnLigne, List<Equipement> equipements, List<PhotoDto> photos, Double latitude,
            Double longitude) {
    }

    record ConditionsLogement(UUID logementId, UUID bailleurId, long loyerMensuelFcfa, Long cautionFcfa,
            EtatAnnonce statut, String titre, boolean visiteDisponible) {
    }

    record DemandeSignalement(@NotBlank @Size(min = 3, max = 500) String motif) {
    }

    record DemandeModeration(@Size(max = 500) String motif) {
    }

    record SignalementDto(UUID id, UUID logementId, String motif, StatutSignalement statut, Instant creeLe,
            Instant traiteLe) {
    }

    record EntreeJournal(UUID id, ActionAuditee action, UUID acteurId, UUID cibleId, String motif, Instant survenuLe) {
    }

    record Statistiques(Map<EtatAnnonce, Long> annoncesParStatut, int tauxOccupationPourcent,
            Map<Campus, Long> loyerMoyenMensuelParCampus) {
    }
}
