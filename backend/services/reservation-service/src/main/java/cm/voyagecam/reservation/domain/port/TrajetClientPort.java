package cm.voyagecam.reservation.domain.port;
import java.util.UUID;

public interface TrajetClientPort {
    void bloquerSiege(UUID departId, int siegeNumero, UUID reservationId);
    void confirmerSiege(UUID departId, int siegeNumero);
}
