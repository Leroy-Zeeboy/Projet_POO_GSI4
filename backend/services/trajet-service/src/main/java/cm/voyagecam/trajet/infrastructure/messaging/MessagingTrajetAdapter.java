package cm.voyagecam.trajet.infrastructure.messaging;

import cm.voyagecam.common.EventEnvelope;
import cm.voyagecam.trajet.domain.port.TrajetEventPublisherPort;
import cm.voyagecam.trajet.infrastructure.config.MessagingConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class MessagingTrajetAdapter implements TrajetEventPublisherPort {
    private final KafkaTemplate<String, String> kafka;
    private final RabbitTemplate rabbit;
    private final ObjectMapper mapper;

    public MessagingTrajetAdapter(KafkaTemplate<String, String> kafka, RabbitTemplate rabbit, ObjectMapper mapper) {
        this.kafka = kafka;
        this.rabbit = rabbit;
        this.mapper = mapper;
    }

    @Override
    public void publierSiegeBloque(UUID departId, int numeroSiege, UUID reservationId, Instant expireAt) {
        EventEnvelope<Map<String, Object>> evt = EventEnvelope.of("siege.bloque", "1.0", Map.of(
                "departId", departId.toString(),
                "siegeNumero", numeroSiege,
                "reservationId", reservationId.toString(),
                "expireAt", expireAt.toString()
        ));
        kafka.send("siege.bloque", departId.toString(), toJson(evt));
    }

    @Override
    public void planifierExpirationSiege(UUID departId, int numeroSiege, UUID reservationId) {
        String payload = toJson(Map.of(
                "departId", departId.toString(),
                "siegeNumero", numeroSiege,
                "reservationId", reservationId.toString()
        ));
        rabbit.convertAndSend(MessagingConfig.QUEUE_EXPIRATION_DELAY, payload);
    }

    private String toJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Erreur sérialisation événement", e);
        }
    }
}
