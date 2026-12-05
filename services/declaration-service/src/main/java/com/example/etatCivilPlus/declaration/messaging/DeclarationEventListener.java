package com.example.etatCivilPlus.declaration.messaging;

import com.example.etatCivilPlus.declaration.model.Declaration;
import com.example.etatCivilPlus.declaration.repository.DeclarationRepository;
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
    private final DeclarationRepository declarationRepository;

    public DeclarationEventListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                    DeclarationRepository declarationRepository) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.declarationRepository = declarationRepository;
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
        Long declarationId = Long.valueOf(event.payload().get("declarationId").toString());
        Declaration declaration = declarationRepository.findById(declarationId)
                .orElseThrow(() -> new IllegalStateException(
                        "No declaration found for signed act event: " + declarationId));
        declaration.setStatut("SIGNEE");
        declaration.setActeId(event.payload().get("acteId").toString());
        declarationRepository.save(declaration);
    }
}
