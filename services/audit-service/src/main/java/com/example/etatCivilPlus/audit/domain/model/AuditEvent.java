package com.example.etatCivilPlus.audit.domain.model;

import java.time.Instant;
import java.util.Map;

public record AuditEvent(String eventId, String eventType, int version, Instant occurredAt,
                         String producer, Map<String, Object> payload) {}
