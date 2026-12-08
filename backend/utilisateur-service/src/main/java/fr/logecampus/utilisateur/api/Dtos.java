package fr.logecampus.utilisateur.api;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import fr.logecampus.utilisateur.domaine.audit.ActionAuditee;
import fr.logecampus.utilisateur.domaine.bailleur.DecisionAdministrateur;
import fr.logecampus.utilisateur.domaine.bailleur.EtatBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.NaturePiece;
import fr.logecampus.utilisateur.domaine.bailleur.Operateur;
import fr.logecampus.utilisateur.domaine.bailleur.TypePiece;
import fr.logecampus.utilisateur.domaine.etudiant.Campus;
import fr.logecampus.utilisateur.domaine.etudiant.EtatInscription;
import fr.logecampus.utilisateur.domaine.etudiant.TypeLogement;
import fr.logecampus.utilisateur.domaine.otp.CanalOtp;
import fr.logecampus.utilisateur.domaine.otp.FinaliteOtp;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * DTO du contrat openapi.yaml. RG-02 : aucune réponse ne contient le téléphone du bailleur,
 * seulement {@code numeroRetraitMasque}.
 */
final class Dtos {

    private Dtos() {
    }

    record CompteBailleur(UUID id, String nomComplet, EtatBailleur statut, String motifDecision,
            String numeroRetraitMasque, Operateur operateurRetrait, Instant soumisLe, Instant decideLe) {
    }

    record Piece(UUID id, NaturePiece nature, String typeMime, Instant deposeeLe) {
    }

    record DossierBailleur(UUID id, String nomComplet, TypePiece typePiece, String numeroPiece, String adresse,
            EtatBailleur statut, String numeroRetraitMasque, List<Piece> pieces, Instant soumisLe) {
    }

    record PageReponse<T>(List<T> contenu, int page, int taille, long total) {
    }

    record DecisionBailleur(@NotNull DecisionAdministrateur decision, @Size(max = 500) String motif) {
    }

    record DemandeSuspension(@NotBlank @Size(min = 3, max = 500) String motif) {
    }

    record UrlPiece(String url, Instant expireLe) {
    }

    record ProfilEtudiant(UUID id, String nomComplet, Campus campus, TypeLogement typeLogementPrefere,
            Long budgetMaxFcfa, EtatInscription statutInscription, String recuNumero, Instant inscritLe) {
    }

    record ModificationProfilEtudiant(@NotBlank @Size(min = 3, max = 150) String nomComplet, Campus campus,
            TypeLogement typeLogementPrefere, @PositiveOrZero Long budgetMaxFcfa) {
    }

    record DemandeOtp(@NotNull FinaliteOtp finalite, UUID referenceObjet) {
    }

    record OtpEnvoye(UUID otpId, Instant expireLe, Set<CanalOtp> canaux) {
    }

    record VerificationOtp(@NotBlank @Pattern(regexp = "^\\d{6}$") String code) {
    }

    record ConsommationOtp(@NotBlank @Pattern(regexp = "^\\d{6}$") String code, @NotNull UUID utilisateurId,
            @NotNull FinaliteOtp finalite, @NotNull UUID referenceObjet) {
    }

    record OtpVerifie(UUID otpId, Instant verifieLe) {
    }

    record ValidationBailleur(UUID bailleurId, EtatBailleur statut, boolean peutPublier) {
    }

    record EntreeJournal(UUID id, ActionAuditee action, UUID acteurId, UUID cibleId, String motif, Instant survenuLe) {
    }

    record Statistiques(Map<EtatBailleur, Long> bailleursParStatut, Map<EtatInscription, Long> etudiantsParStatut) {
    }
}
