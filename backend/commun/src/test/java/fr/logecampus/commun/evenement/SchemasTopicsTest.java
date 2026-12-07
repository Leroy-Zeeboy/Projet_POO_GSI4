package fr.logecampus.commun.evenement;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Aucun topic sans schéma enregistré (AGENTS.md, section 5.3). */
class SchemasTopicsTest {

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void chaque_topic_a_un_schema_v1_coherent() throws IOException, IllegalAccessException {
        List<String> manquants = new ArrayList<>();
        for (Field champ : Topics.class.getDeclaredFields()) {
            if (!Modifier.isStatic(champ.getModifiers()) || champ.getType() != String.class) {
                continue;
            }
            String topic = (String) champ.get(null);
            try (InputStream flux = getClass().getResourceAsStream("/schemas/" + topic + ".v1.json")) {
                if (flux == null) {
                    manquants.add(topic);
                    continue;
                }
                JsonNode schema = json.readTree(flux);
                assertThat(schema.path("properties").path("type").path("const").asText()).isEqualTo(topic);
                assertThat(schema.path("properties").path("payload").path("required").isArray()).isTrue();
            }
        }
        assertThat(manquants).as("topics sans schéma").isEmpty();
    }

    @Test
    void aucun_schema_ne_transporte_un_numero_de_telephone() throws IOException {
        for (Field champ : Topics.class.getDeclaredFields()) {
            if (!Modifier.isStatic(champ.getModifiers()) || champ.getType() != String.class) {
                continue;
            }
            String topic;
            try {
                topic = (String) champ.get(null);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
            try (InputStream flux = getClass().getResourceAsStream("/schemas/" + topic + ".v1.json")) {
                if (flux == null) {
                    continue;
                }
                JsonNode proprietes = json.readTree(flux).path("properties").path("payload").path("properties");
                proprietes.fieldNames().forEachRemaining(nom -> assertThat(
                        fr.logecampus.commun.confidentialite.VerificationRg02.CHAMPS_INTERDITS)
                        .as("RG-02 : %s.%s", topic, nom)
                        .doesNotContain(nom.toLowerCase(java.util.Locale.ROOT)));
            }
        }
    }
}
