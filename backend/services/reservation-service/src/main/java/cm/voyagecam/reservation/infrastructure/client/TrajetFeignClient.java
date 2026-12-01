package cm.voyagecam.reservation.infrastructure.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "trajet-service", url = "${TRAJET_SERVICE_URL:}")
public interface TrajetFeignClient {
    @PostMapping("/api/v1/departs/{departId}/sieges/{numero}/bloquer")
    void bloquerSiege(@PathVariable UUID departId, @PathVariable int numero, @RequestBody Map<String, UUID> body);

    @PostMapping("/api/v1/departs/{departId}/sieges/{numero}/confirmer")
    void confirmerSiege(@PathVariable UUID departId, @PathVariable int numero);
}
