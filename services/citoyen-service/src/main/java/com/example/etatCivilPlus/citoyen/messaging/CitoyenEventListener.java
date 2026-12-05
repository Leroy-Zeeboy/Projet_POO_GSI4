package com.example.etatCivilPlus.citoyen.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CitoyenEventListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;

    public CitoyenEventListener(ObjectMapper objectMapper, EventInbox eventInbox) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
    }

    @KafkaListener(topics = "${messaging.kafka.events-topic:etatcivil.business-events.v1}")
    @Transactional
    public void consume(String json) {
        BusinessEvent event;
        try {
            event = objectMapper.readValue(json, BusinessEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid business event JSON", exception);
        }
        event.requireSupportedVersion(1);
        if (EventTypes.NAISSANCE_DECLAREE.equals(event.eventType())
                || EventTypes.ACTE_SIGNE.equals(event.eventType())) {
            eventInbox.claim("citoyen-service", event);
        }
    }
}
