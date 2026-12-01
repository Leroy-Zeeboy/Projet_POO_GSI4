package cm.voyagecam.paiement.infrastructure.messaging;

import cm.voyagecam.common.EventEnvelope;
import cm.voyagecam.paiement.domain.model.Paiement;
import cm.voyagecam.paiement.domain.port.PaiementEventPublisherPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class PaiementKafkaAdapter implements PaiementEventPublisherPort {
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public PaiementKafkaAdapter(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @Override
    public void publierPaiementConfirme(Paiement p, Instant dateDepart) {
        EventEnvelope<Map<String, Object>> evt = EventEnvelope.of("paiement.confirme", "1.0", Map.of(
                "paiementId", p.id().toString(),
                "reservationId", p.reservationId().toString(),
                "montant", p.montantFcfa(),
                "mode", p.mode().name(),
                "dateDepart", dateDepart.toString()
        ));
        try {
            kafka.send("paiement.confirme", p.reservationId().toString(), mapper.writeValueAsString(evt));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Erreur sérialisation Kafka", e);
        }
    }
}
