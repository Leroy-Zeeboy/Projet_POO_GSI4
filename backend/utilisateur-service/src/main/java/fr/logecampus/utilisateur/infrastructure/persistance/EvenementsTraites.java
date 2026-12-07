package fr.logecampus.utilisateur.infrastructure.persistance;

import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Idempotence des consommateurs Kafka : un eventId déjà traité est ignoré (evenements.md). */
@Repository
public class EvenementsTraites {

    private final JdbcClient jdbc;

    EvenementsTraites(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Vrai si l'événement n'avait jamais été traité ; il est alors marqué dans la même transaction. */
    public boolean marquerSiNouveau(UUID eventId, String type) {
        return jdbc.sql("INSERT INTO evenement_traite (event_id, type) VALUES (?, ?) ON CONFLICT (event_id) DO NOTHING")
                .params(eventId, type)
                .update() == 1;
    }
}
