package fr.logecampus.notification.infrastructure.kafka;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.notification.application.TraitementEvenements;

/** Lecture de l'enveloppe commune ; un message illisible ne bloque pas la partition. */
class ConsommateurEvenementsTest {

    private final TraitementEvenements traitement = mock(TraitementEvenements.class);
    private final ConsommateurEvenements consommateur = new ConsommateurEvenements(traitement, new ObjectMapper());

    @Test
    void transmet_eventId_type_et_payload() {
        consommateur.recevoirMessage("""
                {"eventId":"7b1d6c1e-2f4a-4b8e-9a51-0c3f2d7e9a10","type":"bailleur.valide","version":1,
                 "occurredAt":"2026-12-02T09:15:00Z","payload":{"bailleurId":"b-1"}}""");

        verify(traitement).traiter("7b1d6c1e-2f4a-4b8e-9a51-0c3f2d7e9a10", "bailleur.valide",
                Map.of("bailleurId", "b-1"));
    }

    @Test
    void message_illisible_ou_incomplet_ignore() {
        consommateur.recevoirMessage("pas du json");
        consommateur.recevoirMessage("{\"type\":\"bailleur.valide\",\"payload\":{}}");

        verify(traitement, never()).traiter(anyString(), eq("bailleur.valide"), any());
    }
}
