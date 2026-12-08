package cm.concourscam.paiement;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Formes JSON échangées avec l'extérieur. Elles doivent suivre exactement le contrat. */
public final class Dto {

    private Dto() {
    }

    /** Corps de POST /api/paiements. Pas de montant : il vient de la candidature. */
    public record DemandePaiement(UUID candidatureId, Operateur operateur, String telephone) {
    }

    /** Un paiement tel que le contrat le décrit (schéma Paiement). */
    public record PaiementReponse(
            UUID id,
            UUID candidatureId,
            UUID concoursId,
            String numeroCandidature,
            long montant,
            Operateur operateur,
            String telephoneMasque,
            StatutPaiement statut,
            String motifEchec,
            String referenceOperateur,
            OffsetDateTime dateCreation,
            OffsetDateTime expireLe,
            OffsetDateTime dateConfirmation) {

        public static PaiementReponse de(Paiement p) {
            return new PaiementReponse(
                    p.getId(), p.getCandidatureId(), p.getConcoursId(), p.getNumeroCandidature(),
                    p.getMontant(), p.getOperateur(), masquerTelephone(p.getTelephone()), p.getStatut(),
                    p.getMotifEchec(), p.getReferenceOperateur(), p.getDateCreation(),
                    p.getExpireLe(), p.getDateConfirmation());
        }
    }

    /** Corps du webhook envoyé par un opérateur (schéma ConfirmationOperateur). */
    
    public record ConfirmationOperateur(String reference, String resultat, Long montant, String motif) {
    }

    /** "+237677000000" devient "+2376****0000". Ne jamais renvoyer le numéro complet. */
    static String masquerTelephone(String telephone) {
        if (telephone == null) {
            return null;
        }
        int n = telephone.length();
        if (n <= 9) {
            return "*".repeat(n); // trop court : on ne montre rien
        }
        return telephone.substring(0, 5) + "*".repeat(n - 9) + telephone.substring(n - 4);
    }
}
