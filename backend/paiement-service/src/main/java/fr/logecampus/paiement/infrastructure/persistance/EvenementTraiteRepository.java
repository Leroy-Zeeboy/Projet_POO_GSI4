package fr.logecampus.paiement.infrastructure.persistance;

import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Idempotence des consommateurs Kafka : un eventId déjà traité est ignoré. */
@Repository
public class EvenementTraiteRepository {

    private final JdbcClient jdbc;

    public EvenementTraiteRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Vrai si l'événement est vu pour la première fois. */
    public boolean marquer(UUID eventId, String type) {
        return jdbc.sql("INSERT INTO evenement_traite (event_id, type) VALUES (:id, :type) ON CONFLICT DO NOTHING")
                .param("id", eventId).param("type", type).update() == 1;
    }
}
