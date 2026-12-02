package cm.voyagecam.reservation.infrastructure.messaging;

import cm.voyagecam.reservation.application.ReservationApplicationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PaiementConfirmeListener {
    private final ReservationApplicationService service;
    private final ObjectMapper mapper;

    public PaiementConfirmeListener(ReservationApplicationService service, ObjectMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "paiement.confirme", groupId = "reservation-service")
    public void onPaiementConfirme(String payload) throws Exception {
        JsonNode data = mapper.readTree(payload).path("data");
        UUID resId = UUID.fromString(data.get("reservationId").asText());
        Instant dateDepart = Instant.parse(data.path("dateDepart").asText(Instant.now().plusSeconds(86400).toString()));
        service.confirmerApresPaiement(resId, dateDepart);
    }
}
