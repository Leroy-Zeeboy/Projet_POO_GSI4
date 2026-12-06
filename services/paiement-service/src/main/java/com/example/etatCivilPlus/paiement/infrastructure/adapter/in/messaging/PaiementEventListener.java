package com.example.etatCivilPlus.paiement.infrastructure.adapter.in.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.example.etatCivilPlus.paiement.application.port.in.ProcessGeneratedDocument;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PaiementEventListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final ProcessGeneratedDocument processGeneratedDocument;

    public PaiementEventListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                 ProcessGeneratedDocument processGeneratedDocument) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.processGeneratedDocument = processGeneratedDocument;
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
        if (!EventTypes.DOCUMENT_GENERE.equals(event.eventType())) {
            return;
        }
        Object demandeIdValue = event.payload().get("demandeId");
        if (demandeIdValue == null) {
            return;
        }
        if (!eventInbox.claim("paiement-service", event)) {
            return;
        }
        Long demandeId = Long.valueOf(demandeIdValue.toString());
        processGeneratedDocument.marquerDocumentGenere(demandeId);
    }
}
