package com.example.etatCivilPlus.events;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public record BusinessCommand(
        UUID commandId,
        String commandType,
        int version,
        Instant submittedAt,
        String producer,
        Map<String, Object> payload
) {
    public BusinessCommand {
        if (commandId == null || commandType == null || commandType.isBlank()
                || version < 1 || submittedAt == null
                || producer == null || producer.isBlank() || payload == null) {
            throw new IllegalArgumentException("Invalid business command envelope");
        }
        payload = Collections.unmodifiableMap(new LinkedHashMap<>(payload));
    }

    public void requireSupportedVersion(int supportedVersion) {
        if (version != supportedVersion) {
            throw new IllegalArgumentException(
                    "Unsupported command version " + version + " for " + commandType);
        }
    }
}
