package cm.voyagecam.agence.domain.model;

import cm.voyagecam.common.BusinessException;
import java.util.UUID;

public record Agence(UUID id, String nom, String ville, String telephone) {
    public Agence {
        if (nom == null || nom.isBlank()) throw new BusinessException(400, "AGENCE_NOM_INVALIDE", "Le nom de l'agence est obligatoire");
        if (ville == null || ville.isBlank()) throw new BusinessException(400, "AGENCE_VILLE_INVALIDE", "La ville est obligatoire");
    }
}
