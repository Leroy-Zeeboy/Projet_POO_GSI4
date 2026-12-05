package com.example.etatCivilPlus.verification.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.EventTypes;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class VerificationEventListener {
    private static final DefaultRedisScript<Long> PROJECT_EVENT = new DefaultRedisScript<>("""
            if redis.call('EXISTS', KEYS[1]) == 1 then
                return 0
            end
            redis.call('SET', KEYS[1], '1')
            redis.call('SET', KEYS[2], ARGV[1])
            return 1
            """, Long.class);

    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redis;

    public VerificationEventListener(ObjectMapper objectMapper, StringRedisTemplate redis) {
        this.objectMapper = objectMapper;
        this.redis = redis;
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
        if (!EventTypes.ACTE_SIGNE.equals(event.eventType())
                && !EventTypes.ACTE_REVOQUE.equals(event.eventType())) {
            return;
        }

        Map<String, Object> payload = event.payload();
        String numeroNational = required(payload, "numeroNational");
        String statut = EventTypes.ACTE_REVOQUE.equals(event.eventType()) ? "REVOQUE" : "ACTIF";
        redis.execute(
                PROJECT_EVENT,
                List.of("verification:event:" + event.eventId(),
                        "acte:verification:" + numeroNational),
                statut
        );
    }

    private String required(Map<String, Object> payload, String field) {
        Object value = payload.get(field);
        if (!(value instanceof String string) || string.isBlank()) {
            throw new IllegalArgumentException("Event payload is missing " + field);
        }
        return string;
    }
}
