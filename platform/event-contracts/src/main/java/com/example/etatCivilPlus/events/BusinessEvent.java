package com.example.etatCivilPlus.events;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public record BusinessEvent(
        UUID eventId,
        String eventType,
        int version,
        Instant occurredAt,
        String producer,
        Map<String, Object> payload
) {
    public BusinessEvent {
        if (eventId == null || eventType == null || eventType.isBlank()
                || version < 1 || occurredAt == null
                || producer == null || producer.isBlank() || payload == null) {
            throw new IllegalArgumentException("Invalid business event envelope");
        }
        payload = Collections.unmodifiableMap(new LinkedHashMap<>(payload));
    }

    public void requireSupportedVersion(int supportedVersion) {
        if (version != supportedVersion) {
            throw new IllegalArgumentException(
                    "Unsupported event version " + version + " for " + eventType);
        }
    }
}
