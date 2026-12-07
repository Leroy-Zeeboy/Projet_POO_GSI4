package fr.logecampus.paiement.domaine;

import java.util.Optional;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** Conditions financières d'un logement, lues dans logement-service (le client n'envoie jamais de montant). */
public interface ConditionsLogements {

    Optional<Conditions> lire(UUID logementId);

    record Conditions(UUID logementId, UUID bailleurId, MontantFcfa loyerMensuel, MontantFcfa caution, String statut) {

        /** RG-05 : sans caution configurée, pas de réservation en ligne. */
        public boolean reservable() {
            return caution != null && !caution.equals(MontantFcfa.ZERO) && "PUBLIEE".equals(statut);
        }
    }
}
