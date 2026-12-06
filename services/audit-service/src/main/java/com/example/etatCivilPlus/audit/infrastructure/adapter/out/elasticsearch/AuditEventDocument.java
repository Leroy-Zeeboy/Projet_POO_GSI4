package com.example.etatCivilPlus.audit.infrastructure.adapter.out.elasticsearch;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.time.Instant;
import java.util.Map;

@Document(indexName = "etatcivil-audit-events")
public class AuditEventDocument {
    @Id
    private String eventId;
    private String eventType;
    private int version;
    private Instant occurredAt;
    private String producer;
    private Map<String, Object> payload;

    public AuditEventDocument() {}

    public AuditEventDocument(String eventId, String eventType, int version, Instant occurredAt,
                              String producer, Map<String, Object> payload) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.version = version;
        this.occurredAt = occurredAt;
        this.producer = producer;
        this.payload = payload;
    }

    public String getEventId() { return eventId; }
    public String getEventType() { return eventType; }
    public int getVersion() { return version; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getProducer() { return producer; }
    public Map<String, Object> getPayload() { return payload; }
}
