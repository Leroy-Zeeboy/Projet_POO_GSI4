package cm.voyagecam.trajet.infrastructure.messaging;

import cm.voyagecam.trajet.application.TrajetApplicationService;
import cm.voyagecam.trajet.infrastructure.config.MessagingConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SiegeExpirationListener {
    private final TrajetApplicationService service;
    private final ObjectMapper mapper;

    public SiegeExpirationListener(TrajetApplicationService service, ObjectMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @RabbitListener(queues = MessagingConfig.QUEUE_EXPIRATION)
    public void onExpiration(String payload) throws Exception {
        JsonNode node = mapper.readTree(payload);
        UUID departId = UUID.fromString(node.get("departId").asText());
        int siege = node.get("siegeNumero").asInt();
        service.libererSiegeSiNonVendu(departId, siege);
    }
}
