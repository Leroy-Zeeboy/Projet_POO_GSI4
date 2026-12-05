package com.example.etatCivilPlus.audit.messaging;

import com.example.etatCivilPlus.events.BusinessEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AuditEventListener {
    private final ObjectMapper objectMapper;
    private final ElasticsearchOperations elasticsearchOperations;

    public AuditEventListener(ObjectMapper objectMapper, ElasticsearchOperations elasticsearchOperations) {
        this.objectMapper = objectMapper;
        this.elasticsearchOperations = elasticsearchOperations;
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
        elasticsearchOperations.save(new AuditEventDocument(
                event.eventId().toString(),
                event.eventType(),
                event.version(),
                event.occurredAt(),
                event.producer(),
                event.payload()
        ));
    }
}
