package cm.voyagecam.agence.domain.port;

import cm.voyagecam.agence.domain.model.Ligne;
import java.util.Optional;
import java.util.UUID;

public interface LigneRepositoryPort {
    Ligne sauvegarder(Ligne ligne);
    Optional<Ligne> trouverParId(UUID id);
}
