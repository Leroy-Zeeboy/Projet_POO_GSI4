package cm.voyagecam.common;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        String eventId,
        String type,
        String version,
        Instant occurredAt,
        T data
) {
    public static <T> EventEnvelope<T> of(String type, String version, T data) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Le type d'événement est obligatoire");
        }
        return new EventEnvelope<>(UUID.randomUUID().toString(), type, version, Instant.now(), data);
    }
}
