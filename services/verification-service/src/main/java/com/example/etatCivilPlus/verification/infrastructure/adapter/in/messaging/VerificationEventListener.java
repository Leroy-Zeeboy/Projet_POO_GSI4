package com.example.etatCivilPlus.verification.infrastructure.adapter.in.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.verification.application.port.in.ProjectVerification;
import com.example.etatCivilPlus.verification.application.port.in.VerificationUpdate;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class VerificationEventListener {
    private final ObjectMapper objectMapper;
    private final ProjectVerification projectVerification;

    public VerificationEventListener(ObjectMapper objectMapper, ProjectVerification projectVerification) {
        this.objectMapper = objectMapper;
        this.projectVerification = projectVerification;
    }

    @KafkaListener(topics = "${messaging.kafka.events-topic:etatcivil.business-events.v1}")
    public void consume(String json) {
        BusinessEvent event;
        try {
            event = objectMapper.readValue(json, BusinessEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid business event JSON", exception);
        }
        event.requireSupportedVersion(1);
        Object value = event.payload().get("numeroNational");
        String numeroNational = value instanceof String number ? number : null;
        projectVerification.projeter(new VerificationUpdate(
                event.eventId(), event.eventType(), numeroNational));
    }
}
