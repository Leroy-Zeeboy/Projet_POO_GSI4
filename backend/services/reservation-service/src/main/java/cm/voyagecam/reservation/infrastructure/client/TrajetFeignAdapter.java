package cm.voyagecam.reservation.infrastructure.client;

import cm.voyagecam.reservation.domain.port.TrajetClientPort;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;

@Component
public class TrajetFeignAdapter implements TrajetClientPort {
    private final TrajetFeignClient client;
    public TrajetFeignAdapter(TrajetFeignClient client) { this.client = client; }

    @Override
    public void bloquerSiege(UUID departId, int siegeNumero, UUID reservationId) {
        client.bloquerSiege(departId, siegeNumero, Map.of("reservationId", reservationId));
    }

    @Override
    public void confirmerSiege(UUID departId, int siegeNumero) {
        client.confirmerSiege(departId, siegeNumero);
    }
}
