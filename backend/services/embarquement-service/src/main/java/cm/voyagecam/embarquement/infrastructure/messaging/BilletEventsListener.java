package cm.voyagecam.embarquement.infrastructure.messaging;

import cm.voyagecam.embarquement.application.EmbarquementApplicationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class BilletEventsListener {
    private final EmbarquementApplicationService service;
    private final ObjectMapper mapper;

    public BilletEventsListener(EmbarquementApplicationService service, ObjectMapper mapper) {
        this.service = service; this.mapper = mapper;
    }

    @KafkaListener(topics = "billet.emis", groupId = "embarquement-service")
    public void onBilletEmis(String payload) throws Exception {
        JsonNode d = mapper.readTree(payload).path("data");
        service.enregistrerBilletEmis(
                UUID.fromString(d.get("billetId").asText()),
                UUID.fromString(d.get("departId").asText()),
                d.get("siegeNumero").asInt(),
                d.get("passager").asText(),
                d.get("qr").asText()
        );
    }

    @KafkaListener(topics = "billet.annule", groupId = "embarquement-service")
    public void onBilletAnnule(String payload) throws Exception {
        JsonNode d = mapper.readTree(payload).path("data");
        service.marquerBilletAnnule(UUID.fromString(d.get("billetId").asText()));
    }
}
