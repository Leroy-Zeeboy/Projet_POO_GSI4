package cm.voyagecam.agence.domain.port;

import cm.voyagecam.agence.domain.model.Agence;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AgenceRepositoryPort {
    Agence sauvegarder(Agence agence);
    Optional<Agence> trouverParId(UUID id);
    List<Agence> listerTout();
}
