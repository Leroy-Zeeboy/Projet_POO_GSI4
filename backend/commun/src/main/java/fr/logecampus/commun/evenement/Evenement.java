package fr.logecampus.commun.evenement;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Enveloppe commune de tous les événements Kafka (voir documentation/evenements.md).
 *
 * @param eventId    identifiant unique ; un consommateur ignore un eventId déjà traité
 * @param type       nom du topic, par exemple « paiement.confirme »
 * @param version    version du schéma enregistré dans Apicurio Registry
 * @param occurredAt moment du fait métier, en UTC
 * @param payload    données propres à l'événement
 */
public record Evenement<T>(UUID eventId, String type, int version, Instant occurredAt, T payload) {

    public Evenement {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(payload, "payload");
        if (version < 1) {
            throw new IllegalArgumentException("La version d'un événement commence à 1");
        }
    }

    public static <T> Evenement<T> nouveau(String type, int version, T payload) {
        return new Evenement<>(UUID.randomUUID(), type, version, Instant.now(), payload);
    }
}
