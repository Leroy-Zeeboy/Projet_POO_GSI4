package cm.voyagecam.reservation.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.UUID;

@FeignClient(name = "trajet-service")
public interface TrajetFeignClient {
    record BlocageReq(UUID reservationId) {}
    record BlocageRes(UUID departId, int siegeNumero, UUID reservationId, Instant expireAt) {}

    @PostMapping("/api/v1/departs/{departId}/sieges/{numero}/bloquer")
    BlocageRes bloquerSiege(@PathVariable UUID departId, @PathVariable int numero, @RequestBody BlocageReq body);

    @PostMapping("/api/v1/departs/{departId}/sieges/{numero}/confirmer")
    void confirmerSiege(@PathVariable UUID departId, @PathVariable int numero);
}
