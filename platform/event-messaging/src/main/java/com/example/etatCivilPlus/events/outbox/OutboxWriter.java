package com.example.etatCivilPlus.events.outbox;

import com.example.etatCivilPlus.events.BusinessCommand;
import com.example.etatCivilPlus.events.BusinessEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class OutboxWriter {
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public OutboxWriter(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public UUID enqueueEvent(String producer, String eventType, Map<String, Object> payload) {
        UUID id = UUID.randomUUID();
        BusinessEvent event = new BusinessEvent(id, eventType, 1, Instant.now(), producer, payload);
        Object aggregateId = payload.getOrDefault("aggregateId",
                payload.getOrDefault("acteId", payload.getOrDefault("declarationId",
                        payload.getOrDefault("paiementId", payload.getOrDefault("citoyenId", id)))));
        enqueue("KAFKA", "etatcivil.business-events.v1", producer + ":" + aggregateId, id, event);
        return id;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public UUID enqueueCommand(String producer, String commandType, String queue, Map<String, Object> payload) {
        UUID id = UUID.randomUUID();
        BusinessCommand command = new BusinessCommand(id, commandType, 1, Instant.now(), producer, payload);
        enqueue("RABBIT", queue, id.toString(), id, command);
        return id;
    }

    private void enqueue(String transport, String destination, String key, UUID id, Object message) {
        try {
            jdbcTemplate.update("""
                    INSERT INTO event_outbox (id, transport, destination, message_key, body)
                    VALUES (?, ?, ?, ?, ?)
                    """, id, transport, destination, key, objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize outbox message", exception);
        }
    }
}
