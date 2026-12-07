package fr.logecampus.maintenance.infrastructure.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import fr.logecampus.maintenance.domaine.BailActif;
import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.TypeIncident;

/** Enveloppe et champs requis des schémas panne.signalee et incident.statut-change v1 ; RG-02. */
class PublicateurKafkaTest {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
    private final ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule())
            .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private final PublicateurKafka publicateur = new PublicateurKafka(kafka, json);

    private final Incident incident = Incident.signaler("inc-1", new BailActif("bail-1", "log-1", "bailleur-1"),
            "etudiant-1", TypeIncident.ELECTRICITE, "Plus de courant", null, Instant.parse("2026-12-06T08:00:00Z"));

    @Test
    void panne_signalee_respecte_le_schema_v1() throws Exception {
        publicateur.panneSignalee(incident);

        JsonNode e = envoye("panne.signalee");
        assertThat(e.get("type").asText()).isEqualTo("panne.signalee");
        assertThat(e.get("version").asInt()).isEqualTo(1);
        assertThat(e.get("eventId").asText()).isNotBlank();
        assertThat(e.get("occurredAt").asText()).endsWith("Z");
        assertThat(e.at("/payload/incidentId").asText()).isEqualTo("inc-1");
        assertThat(e.at("/payload/bailId").asText()).isEqualTo("bail-1");
        assertThat(e.at("/payload/type").asText()).isEqualTo("ELECTRICITE");
        assertThat(e.at("/payload/bailleurId").asText()).isEqualTo("bailleur-1");
        assertThat(e.toString().toLowerCase()).doesNotContain("telephone");
    }

    @Test
    void statut_change_respecte_le_schema_v1() throws Exception {
        incident.planifier("Demain", null, Instant.parse("2026-12-06T09:00:00Z"));
        publicateur.statutChange(incident);

        JsonNode e = envoye("incident.statut-change");
        assertThat(e.at("/payload/incidentId").asText()).isEqualTo("inc-1");
        assertThat(e.at("/payload/statut").asText()).isEqualTo("PLANIFIE");
        assertThat(e.at("/payload/etudiantId").asText()).isEqualTo("etudiant-1");
    }

    private JsonNode envoye(String topic) throws Exception {
        ArgumentCaptor<String> valeur = ArgumentCaptor.forClass(String.class);
        verify(kafka).send(eq(topic), eq("inc-1"), valeur.capture());
        return json.readTree(valeur.getValue());
    }
}
