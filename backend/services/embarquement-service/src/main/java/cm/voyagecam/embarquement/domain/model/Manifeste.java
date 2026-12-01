package cm.voyagecam.embarquement.domain.model;

import cm.voyagecam.common.BusinessException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Manifeste(UUID departId, boolean cloture, Instant clotureAt, List<EmbarquementPassager> passagers) {

    public Manifeste cloturer(Instant maintenant) {
        if (cloture) {
            throw new BusinessException(409, "MANIFESTE_DEJA_CLOTURE", "Ce manifeste est déjà clôturé");
        }
        if (passagers == null || passagers.isEmpty()) {
            throw new BusinessException(409, "MANIFESTE_INCOMPLET", "Impossible de clôturer un manifeste vide");
        }
        boolean incomplet = passagers.stream().anyMatch(p -> !p.estCompletPourManifeste());
        if (incomplet) {
            throw new BusinessException(409, "MANIFESTE_INCOMPLET", "Noms, CNI et contact d'urgence requis pour tous les passagers");
        }
        return new Manifeste(departId, true, maintenant, passagers);
    }
}
