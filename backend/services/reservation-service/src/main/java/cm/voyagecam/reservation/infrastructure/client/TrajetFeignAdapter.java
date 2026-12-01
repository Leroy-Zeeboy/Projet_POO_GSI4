package cm.voyagecam.reservation.infrastructure.client;

import cm.voyagecam.reservation.domain.port.TrajetPort;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.UUID;

@Component
public class TrajetFeignAdapter implements TrajetPort {
    private final TrajetFeignClient client;

    public TrajetFeignAdapter(TrajetFeignClient client) { this.client = client; }

    @Override
    public Instant bloquerSiege(UUID departId, int siegeNumero, UUID reservationId) {
        return client.bloquerSiege(departId, siegeNumero, new TrajetFeignClient.BlocageReq(reservationId)).expireAt();
    }

    @Override
    public void confirmerSiege(UUID departId, int siegeNumero) {
        client.confirmerSiege(departId, siegeNumero);
    }
}
