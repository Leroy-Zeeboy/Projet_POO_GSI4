package com.example.etatCivilPlus.audit.infrastructure.adapter.in.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.etatCivilPlus.audit.application.port.in.RecordAuditEvent;
import com.example.etatCivilPlus.audit.application.port.in.AuditEventInput;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AuditEventListener {
    private final ObjectMapper objectMapper;
    private final RecordAuditEvent recordAuditEvent;

    public AuditEventListener(ObjectMapper objectMapper, RecordAuditEvent recordAuditEvent) {
        this.objectMapper = objectMapper;
        this.recordAuditEvent = recordAuditEvent;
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
        recordAuditEvent.enregistrerEvenement(new AuditEventInput(event.eventId().toString(), event.eventType(),
                event.version(), event.occurredAt(), event.producer(), event.payload()));
    }
}
