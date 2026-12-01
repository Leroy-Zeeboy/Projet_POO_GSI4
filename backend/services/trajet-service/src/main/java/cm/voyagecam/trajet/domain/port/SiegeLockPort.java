package cm.voyagecam.trajet.domain.port;

import java.time.Duration;
import java.util.UUID;

public interface SiegeLockPort {
    boolean tenterBlocage(UUID departId, int numeroSiege, UUID reservationId, Duration ttl);
    void libererBlocage(UUID departId, int numeroSiege);
}
