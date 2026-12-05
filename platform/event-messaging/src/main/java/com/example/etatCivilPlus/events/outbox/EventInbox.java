package com.example.etatCivilPlus.events.outbox;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.BusinessCommand;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class EventInbox {
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public EventInbox(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public boolean claim(String consumer, BusinessEvent event) {
        return claim(consumer, event.eventId(), event.eventType(), event);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public boolean claim(String consumer, BusinessCommand command) {
        return claim(consumer, command.commandId(), command.commandType(), command);
    }

    private boolean claim(String consumer, java.util.UUID id, String type, Object message) {
        try {
            return jdbcTemplate.update("""
                    INSERT INTO event_inbox (consumer, message_id, message_type, message_body)
                    VALUES (?, ?, ?, ?)
                    ON CONFLICT (consumer, message_id) DO NOTHING
                    """, consumer, id, type, objectMapper.writeValueAsString(message)) == 1;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize consumed message", exception);
        }
    }
}
