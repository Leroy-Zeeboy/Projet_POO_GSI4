package com.example.etatCivilPlus.audit.application.port.in;

import java.time.Instant;
import java.util.Map;

public record AuditEventInput(String eventId, String eventType, int version, Instant occurredAt,
                              String producer, Map<String, Object> payload) {}
