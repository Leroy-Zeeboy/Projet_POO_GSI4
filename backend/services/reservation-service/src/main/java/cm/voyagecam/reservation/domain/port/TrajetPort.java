package cm.voyagecam.reservation.domain.port;
import java.time.Instant;
import java.util.UUID;

public interface TrajetPort {
    Instant bloquerSiege(UUID departId, int siegeNumero, UUID reservationId);
    void confirmerSiege(UUID departId, int siegeNumero);
}
