package com.example.etatCivilPlus.events;

import java.util.LinkedHashMap;
import java.util.Map;

public final class EventPayload {
    private EventPayload() {}

    public static Map<String, Object> of(Object... fields) {
        if (fields.length % 2 != 0) {
            throw new IllegalArgumentException("Payload fields must be key/value pairs");
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        for (int i = 0; i < fields.length; i += 2) {
            if (!(fields[i] instanceof String key) || key.isBlank()) {
                throw new IllegalArgumentException("Payload field names must be non-empty strings");
            }
            payload.put(key, fields[i + 1]);
        }
        return payload;
    }
}
