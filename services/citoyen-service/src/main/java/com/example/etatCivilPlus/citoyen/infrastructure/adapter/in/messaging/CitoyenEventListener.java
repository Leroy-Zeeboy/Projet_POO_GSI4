package com.example.etatCivilPlus.citoyen.infrastructure.adapter.in.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.example.etatCivilPlus.citoyen.application.port.in.ProjectCivilStatus;
import com.example.etatCivilPlus.citoyen.application.port.in.CivilStatusUpdate;
import com.example.etatCivilPlus.citoyen.enums.CitoyenProjectionSource;
import com.example.etatCivilPlus.citoyen.enums.CitoyenProjectionStatus;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Component
public class CitoyenEventListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final ProjectCivilStatus projectCivilStatus;

    public CitoyenEventListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                ProjectCivilStatus projectCivilStatus) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.projectCivilStatus = projectCivilStatus;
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
        if (!EventTypes.NAISSANCE_DECLAREE.equals(event.eventType())
                && !EventTypes.ACTE_SIGNE.equals(event.eventType())
                && !EventTypes.ACTE_REVOQUE.equals(event.eventType())) {
            return;
        }
        if (!eventInbox.claim("citoyen-service", event)) {
            return;
        }

        boolean declaration = EventTypes.NAISSANCE_DECLAREE.equals(event.eventType());
        Map<String, Object> payload = event.payload();
        String projectionStatus = text(payload.get("statutValidite"));
        if (projectionStatus == null) projectionStatus = text(payload.get("statut"));
        if (projectionStatus == null) {
            projectionStatus = declaration ? CitoyenProjectionStatus.DECLAREE.name()
                    : EventTypes.ACTE_REVOQUE.equals(event.eventType())
                    ? CitoyenProjectionStatus.REVOQUE.name() : CitoyenProjectionStatus.ACTIF.name();
        }
        projectCivilStatus.projeterEvenement(new CivilStatusUpdate(event.eventId(), event.eventType(),
                event.occurredAt(), declaration ? CitoyenProjectionSource.DECLARATION : CitoyenProjectionSource.ACTE,
                required(payload, declaration ? "declarationId" : "acteId"),
                required(payload, "citoyenId"), text(payload.get("numero")),
                text(payload.get("numeroNational")), text(payload.get("type")), projectionStatus));
    }

    private String required(Map<String, Object> payload, String field) {
        String value = text(payload.get(field));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Business event is missing " + field);
        }
        return value;
    }

    private String text(Object value) {
        return value == null ? null : value.toString();
    }
}
