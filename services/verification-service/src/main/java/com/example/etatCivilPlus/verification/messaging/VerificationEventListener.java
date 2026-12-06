package com.example.etatCivilPlus.verification.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.verification.services.interfaces.VerificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Component
public class VerificationEventListener {
    private final ObjectMapper objectMapper;
    private final VerificationService verificationService;

    public VerificationEventListener(ObjectMapper objectMapper, VerificationService verificationService) {
        this.objectMapper = objectMapper;
        this.verificationService = verificationService;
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
        verificationService.projeter(event);
    }
}
