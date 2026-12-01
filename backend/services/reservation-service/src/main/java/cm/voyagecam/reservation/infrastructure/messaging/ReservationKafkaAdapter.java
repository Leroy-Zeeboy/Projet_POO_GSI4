package cm.voyagecam.reservation.infrastructure.messaging;

import cm.voyagecam.common.EventEnvelope;
import cm.voyagecam.reservation.domain.model.Billet;
import cm.voyagecam.reservation.domain.port.ReservationEventPublisherPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ReservationKafkaAdapter implements ReservationEventPublisherPort {
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public ReservationKafkaAdapter(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @Override
    public void publierBilletEmis(Billet b) {
        envoyer("billet.emis", b);
    }

    @Override
    public void publierBilletAnnule(Billet b) {
        envoyer("billet.annule", b);
    }

    private void envoyer(String topic, Billet b) {
        EventEnvelope<Map<String, Object>> evt = EventEnvelope.of(topic, "1.0", Map.of(
                "billetId", b.getId().toString(),
                "departId", b.getDepartId().toString(),
                "siegeNumero", b.getSiegeNumero(),
                "passager", b.getNomPassager(),
                "qr", b.getQrCode()
        ));
        try {
            kafka.send(topic, b.getId().toString(), mapper.writeValueAsString(evt));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Erreur sérialisation Kafka", e);
        }
    }
}
