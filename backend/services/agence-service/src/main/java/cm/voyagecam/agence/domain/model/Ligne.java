package cm.voyagecam.agence.domain.model;

import cm.voyagecam.common.BusinessException;
import java.util.UUID;

public record Ligne(UUID id, UUID agenceId, String villeDepart, String villeArrivee, TarifLigne tarif) {
    public Ligne {
        if (villeDepart == null || villeDepart.isBlank() || villeArrivee == null || villeArrivee.isBlank()) {
            throw new BusinessException(400, "LIGNE_INVALIDE", "Les villes de départ et d'arrivée sont obligatoires");
        }
        if (villeDepart.equalsIgnoreCase(villeArrivee)) {
            throw new BusinessException(400, "LIGNE_INVALIDE", "Départ et arrivée doivent être différents");
        }
    }
}
