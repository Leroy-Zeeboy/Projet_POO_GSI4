package cm.voyagecam.embarquement.infrastructure.messaging;

import cm.voyagecam.common.EventEnvelope;
import cm.voyagecam.embarquement.domain.model.EmbarquementPassager;
import cm.voyagecam.embarquement.domain.port.EmbarquementEventPublisherPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EmbarquementKafkaAdapter implements EmbarquementEventPublisherPort {
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public EmbarquementKafkaAdapter(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka; this.mapper = mapper;
    }

    @Override
    public void publierPassagerEmbarque(EmbarquementPassager p) {
        EventEnvelope<Map<String, Object>> evt = EventEnvelope.of("passager.embarque", "1.0", Map.of(
                "billetId", p.billetId().toString(),
                "departId", p.departId().toString(),
                "scanneAt", p.scanneAt().toString()
        ));
        try {
            kafka.send("passager.embarque", p.departId().toString(), mapper.writeValueAsString(evt));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Erreur sérialisation Kafka", e);
        }
    }
}
