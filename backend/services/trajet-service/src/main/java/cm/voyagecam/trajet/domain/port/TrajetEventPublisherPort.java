package cm.voyagecam.trajet.domain.port;

import java.time.Instant;
import java.util.UUID;

public interface TrajetEventPublisherPort {
    void publierSiegeBloque(UUID departId, int numeroSiege, UUID reservationId, Instant expireAt);
    void planifierExpirationSiege(UUID departId, int numeroSiege, UUID reservationId);
}
