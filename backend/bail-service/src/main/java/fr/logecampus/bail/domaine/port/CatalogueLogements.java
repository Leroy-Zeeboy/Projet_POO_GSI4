package fr.logecampus.bail.domaine.port;

import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** Contrôle immédiat auprès de logement-service : le client n'envoie jamais de montant (architecture.md 2.4). */
public interface CatalogueLogements {

    ConditionsLogement conditions(UUID logementId);

    record ConditionsLogement(UUID logementId, UUID bailleurId, MontantFcfa loyerMensuel, MontantFcfa caution,
            String statut, String titre, boolean visiteDisponible) {

        public boolean publiee() {
            return "PUBLIEE".equals(statut);
        }
    }
}
