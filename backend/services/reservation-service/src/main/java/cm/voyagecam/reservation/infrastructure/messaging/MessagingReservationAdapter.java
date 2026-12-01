package cm.voyagecam.reservation.infrastructure.messaging;

import cm.voyagecam.common.EventEnvelope;
import cm.voyagecam.reservation.domain.model.Billet;
import cm.voyagecam.reservation.domain.port.ReservationEventPublisherPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class MessagingReservationAdapter implements ReservationEventPublisherPort {
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public MessagingReservationAdapter(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka; this.mapper = mapper;
    }

    @Override
    public void publierBilletEmis(Billet b) {
        try {
            EventEnvelope<Map<String, Object>> evt = EventEnvelope.of("billet.emis", "1.0", Map.of(
                    "billetId", b.id().toString(),
                    "departId", b.departId().toString(),
                    "siegeNumero", b.siegeNumero(),
                    "passager", b.passagerNom(),
                    "telephone", b.passagerTelephone(),
                    "qr", b.qrContenu()
            ));
            kafka.send("billet.emis", b.id().toString(), mapper.writeValueAsString(evt));
        } catch (Exception e) {
            throw new IllegalStateException("Erreur publication billet.emis", e);
        }
    }
}
