package com.example.etatCivilPlus.declaration.infrastructure.adapter.in.messaging;

import com.example.etatCivilPlus.declaration.application.port.in.ProcessSignedAct;
import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DeclarationEventListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final ProcessSignedAct processSignedAct;

    public DeclarationEventListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                    ProcessSignedAct processSignedAct) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.processSignedAct = processSignedAct;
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
        if (!EventTypes.ACTE_SIGNE.equals(event.eventType()) || event.payload().get("declarationId") == null) {
            return;
        }
        if (!eventInbox.claim("declaration-service", event)) {
            return;
        }
        Object declarationId = event.payload().get("declarationId");
        Object acteId = event.payload().get("acteId");
        if (acteId == null || acteId.toString().isBlank()) {
            throw new IllegalArgumentException("ACTE_SIGNE event is missing acteId");
        }
        processSignedAct.traiterActeSigne(Long.valueOf(declarationId.toString()), acteId.toString());
    }
}
