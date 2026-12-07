package fr.logecampus.paiement.api;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.PeriodeLoyer;
import fr.logecampus.paiement.domaine.TypePaiement;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO de l'API (contrat openapi.yaml). Aucun numéro complet en sortie : seulement des numéros masqués (RG-02, EF-41).
 */
public final class Dtos {

    private Dtos() {
    }

    /** Aucun montant : le serveur le calcule. Les champs exigés dépendent du type. */
    public record DemandePaiementDto(
            @NotNull(message = "Le type est obligatoire.") TypePaiement type,
            @NotNull(message = "L'opérateur est obligatoire.") Operateur operateur,
            @NotBlank(message = "Le numéro Mobile Money est obligatoire.")
            @Pattern(regexp = "^(237)?6\\d{8}$", message = "Numéro Mobile Money camerounais invalide.")
            String numeroPayeur,
            @Size(min = 2, max = 120, message = "Le nom complet doit compter de 2 à 120 caractères.") String nomComplet,
            UUID logementId,
            UUID bailId,
            PeriodeLoyer periode) {
    }

    public record PaiementDto(UUID id, TypePaiement type, String statut, long montantFcfa, Operateur operateur,
            String numeroPayeurMasque, String referenceOperateur, UUID logementId, UUID bailId, PeriodeLoyer periode,
            List<String> moisCouverts, long penaliteFcfa, String quittanceNumero, String motifEchec, Instant creeLe,
            Instant traiteLe) {
    }

    public record PageDto<T>(List<T> elements, int page, int taille, long total) {
    }

    public record EcheanceDto(String mois, LocalDate dateEcheance, long montantFcfa, long penaliteFcfa, String statut,
            String quittanceNumero) {
    }

    public record EcheancierDto(UUID bailId, long loyerMensuelFcfa, long loyerAnnuelFcfa, EcheanceDto prochaineEcheance,
            List<EcheanceDto> echeances) {
    }

    public record DecompteCautionDto(UUID bailId, long cautionFcfa, long degradationsFcfa, long loyersImpayesFcfa,
            long montantRestitueFcfa, String statut, LocalDate dateSortie, LocalDate dateLimiteVersement) {
    }

    public record QuittanceDto(String numero, UUID paiementId, TypePaiement type, long montantFcfa,
            String referenceOperateur, UUID logementId, UUID bailId, List<String> moisCouverts, Instant emiseLe,
            boolean pdfDisponible) {
    }

    public record SoldeBailleurDto(long soldeFcfa, String numeroRetraitMasque, Operateur operateurRetrait,
            Instant misAJourLe) {
    }

    public record MouvementDto(UUID id, String sens, String nature, long montantFcfa, UUID logementId, String reference,
            Instant le) {
    }

    public record CompteCollecteDto(long liquiditesFcfa, long soldesDusBailleursFcfa, long encaissementsNetsFcfa,
            Instant misAJourLe) {
    }

    public record TransactionDto(UUID id, String nature, long montantFcfa, String referenceOperateur, String operateur,
            UUID logementId, UUID bailleurId, String statut, Instant le) {
    }

    public record DemandeRetraitDto(
            @NotNull(message = "Le montant est obligatoire.") @Min(value = 1, message = "Le montant doit être d'au moins 1 FCFA.")
            Long montantFcfa) {
    }

    public record RetraitDto(UUID id, long montantFcfa, String statut, String numeroRetraitMasque, Operateur operateur,
            String referenceOperateur, String motifEchec, Instant demandeLe, Instant traiteLe) {
    }

    public record EcartDto(String type, String referenceOperateur, String referenceClient, Long montantGrandLivreFcfa,
            Long montantOperateurFcfa) {
    }

    public record RapprochementDto(LocalDate du, LocalDate au, int concordantes, List<EcartDto> ecarts) {
    }

    public record EntreeAuditDto(UUID id, String action, String acteur, UUID cibleId, Long montantFcfa, String details,
            Instant le) {
    }
}
