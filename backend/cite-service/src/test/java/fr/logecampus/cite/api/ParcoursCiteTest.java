package fr.logecampus.cite.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.cite.application.GestionCandidatures;
import fr.logecampus.commun.evenement.Topics;

/**
 * Parcours 6 de bout en bout sur PostgreSQL (Testcontainers) : G01 ouverture, E14 candidature,
 * G02 classement, attribution, désistement et liste d'attente, G03 états des lieux et caution restituée.
 */
@Testcontainers
@SpringBootTest(properties = {
        "spring.cloud.consul.enabled=false",
        "spring.cloud.consul.discovery.enabled=false",
        "logecampus.stockage.mode=simule",
        "logecampus.cite.expiration.active=false"
})
@AutoConfigureMockMvc
class ParcoursCiteTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    @DynamicPropertySource
    static void base(DynamicPropertyRegistry registre) {
        registre.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registre.add("spring.datasource.username", POSTGRES::getUsername);
        registre.add("spring.datasource.password", POSTGRES::getPassword);
    }

    private static final byte[] PDF = "%PDF-1.7 certificat de scolarite".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    HorlogeReglable horloge;
    @Autowired
    GestionCandidatures gestionCandidatures;
    @MockitoBean
    KafkaTemplate<String, String> kafka;
    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void parcours_cite_complet() throws Exception {
        // G01 : session créée fermée, critères publiés avant l'ouverture (RG-14).
        JsonNode session = lire(mvc.perform(post("/api/cite/sessions").with(gestionnaire())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"residence":"Cité de Ngoa-Ekellé","anneeAcademique":"2026-2027",
                                 "chambresDisponibles":2,"cautionFcfa":20000}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etat").value("FERMEE"))
                .andExpect(jsonPath("$.criteres.poidsInscriptionActive").value(40))
                .andExpect(jsonPath("$.criteres.publiesLe").isNotEmpty()));
        String sessionId = session.get("id").asText();

        // Avant l'ouverture, aucune candidature.
        mvc.perform(post("/api/cite/sessions/" + sessionId + "/candidatures").with(etudiant("e-avant"))
                        .contentType(MediaType.APPLICATION_JSON).content(candidature("A0", true, 10, "AUCUNE_DIFFICULTE")))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/cite/sessions/" + sessionId + "/ouverture").with(gestionnaire()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.etat").value("OUVERTE"));

        // E14 : trois candidatures complètes. Scores : e1 = 10000, e2 = 7000, e3 = 4000.
        String c1 = candidater(sessionId, "e1", candidature("M1", true, 300, "GRANDE_DIFFICULTE"));
        String c2 = candidater(sessionId, "e2", candidature("M2", true, 150, "DIFFICULTE_MODEREE"));
        String c3 = candidater(sessionId, "e3", candidature("M3", true, 0, "AUCUNE_DIFFICULTE"));

        // Une seule candidature par étudiant et par session.
        mvc.perform(post("/api/cite/sessions/" + sessionId + "/candidatures").with(etudiant("e1"))
                        .contentType(MediaType.APPLICATION_JSON).content(candidature("M1", true, 1, "AUCUNE_DIFFICULTE")))
                .andExpect(status().isConflict());

        // Contrôle du type réel des pièces : un exécutable renommé est refusé.
        String c4 = creer(sessionId, "e4", candidature("M4", false, 5, "AUCUNE_DIFFICULTE"));
        mvc.perform(multipart("/api/cite/candidatures/" + c4 + "/pieces")
                        .file(new MockMultipartFile("fichier", "piece.pdf", "application/pdf", "MZ\u0090binaire".getBytes()))
                        .with(etudiant("e4")))
                .andExpect(status().isBadRequest());
        // Dépôt impossible sans pièce : la candidature reste à compléter et hors classement.
        mvc.perform(post("/api/cite/candidatures/" + c4 + "/depot").with(etudiant("e4")))
                .andExpect(status().isConflict());

        // EF-51 : statut et rang indicatif visibles par l'étudiant.
        mvc.perform(get("/api/cite/candidatures/moi").with(etudiant("e2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].etat").value("DEPOSEE"))
                .andExpect(jsonPath("$[0].rangIndicatif").value(2))
                .andExpect(jsonPath("$[0].nombreCandidats").value(3));

        // Un étudiant ne lit pas la candidature d'un autre ; il ne voit pas le classement.
        mvc.perform(get("/api/cite/candidatures/" + c1).with(etudiant("e2"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/cite/sessions/" + sessionId + "/classement").with(etudiant("e2")))
                .andExpect(status().isForbidden());

        // G02 : clôture, classement provisoire puis validation de la liste.
        mvc.perform(post("/api/cite/sessions/" + sessionId + "/cloture").with(gestionnaire()))
                .andExpect(jsonPath("$.etat").value("CLOTUREE"));
        mvc.perform(post("/api/cite/candidatures/" + c1 + "/attribution").with(gestionnaire())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"chambre\":\"A-1\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/cite/sessions/" + sessionId + "/classement/validation").with(gestionnaire()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].candidatureId").value(c1))
                .andExpect(jsonPath("$[0].score").value(10_000))
                .andExpect(jsonPath("$[1].candidatureId").value(c2))
                .andExpect(jsonPath("$[2].candidatureId").value(c3))
                .andExpect(jsonPath("$[2].etat").value("LISTE_ATTENTE"));
        mvc.perform(get("/api/cite/sessions/" + sessionId + "/liste-attente").with(gestionnaire()))
                .andExpect(jsonPath("$[0].id").value(c3))
                .andExpect(jsonPath("$[0].rangIndicatif").value(3));

        // EF-53 : attribution avec délai et événement candidature.attribuee.
        attribuer(c1, "A-1").andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("ATTRIBUEE"))
                .andExpect(jsonPath("$.dateLimiteAcceptation").isNotEmpty());
        attribuer(c2, "A-1").andExpect(status().isConflict());
        attribuer(c2, "A-2").andExpect(status().isOk());
        attribuer(c3, "A-3").andExpect(status().isConflict());
        verify(kafka, times(2)).send(eq(Topics.CANDIDATURE_ATTRIBUEE), anyString(),
                argThat(message -> message.contains("\"chambre\":\"A-")
                        && message.contains("\"dateLimiteAcceptation\"") && !message.contains("telephone")));

        // EF-55 : désistement de e2, la chambre A-2 passe au premier de la liste d'attente.
        mvc.perform(post("/api/cite/candidatures/" + c2 + "/desistement").with(etudiant("e2")))
                .andExpect(jsonPath("$.etat").value("DESISTEE"));
        mvc.perform(get("/api/cite/candidatures/" + c3).with(etudiant("e3")))
                .andExpect(jsonPath("$.etat").value("ATTRIBUEE"))
                .andExpect(jsonPath("$.chambre").value("A-2"));
        verify(kafka, times(1)).send(eq(Topics.CANDIDATURE_ATTRIBUEE), eq(c3), anyString());

        // e1 accepte ; e3 laisse passer le délai : son attribution expire.
        mvc.perform(post("/api/cite/candidatures/" + c1 + "/acceptation").with(etudiant("e1")))
                .andExpect(jsonPath("$.accepteeLe").isNotEmpty());
        horloge.avancer(Duration.ofHours(73));
        assertThat(gestionCandidatures.expirerAttributions()).isEqualTo(1);
        mvc.perform(get("/api/cite/candidatures/" + c3).with(gestionnaire()))
                .andExpect(jsonPath("$.etat").value("DESISTEE"));
        mvc.perform(post("/api/cite/candidatures/" + c3 + "/acceptation").with(etudiant("e3")))
                .andExpect(status().isConflict());

        // G03 : la sortie exige une entrée signée.
        mvc.perform(post("/api/cite/candidatures/" + c1 + "/etats-des-lieux").with(gestionnaire())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"type\":\"SORTIE\"}"))
                .andExpect(status().isConflict());
        String entree = ouvrirEtatDesLieux(c1, "ENTREE");
        mvc.perform(post("/api/cite/etats-des-lieux/" + entree + "/signature").with(gestionnaire()))
                .andExpect(status().isConflict());
        renseigner(entree, Map.of());
        mvc.perform(multipart("/api/cite/etats-des-lieux/" + entree + "/photos")
                        .file(new MockMultipartFile("fichier", "porte.png", "image/png", PNG)).with(gestionnaire()))
                .andExpect(jsonPath("$.nombrePhotos").value(1));
        mvc.perform(multipart("/api/cite/etats-des-lieux/" + entree + "/photos")
                        .file(new MockMultipartFile("fichier", "porte.pdf", "application/pdf", PDF)).with(gestionnaire()))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/cite/etats-des-lieux/" + entree + "/signature").with(gestionnaire()))
                .andExpect(jsonPath("$.statut").value("SIGNE"))
                .andExpect(jsonPath("$.signeLe").isNotEmpty());

        // Une fois les clés remises, le désistement n'est plus possible.
        mvc.perform(post("/api/cite/candidatures/" + c1 + "/desistement").with(etudiant("e1")))
                .andExpect(status().isConflict());

        String sortie = ouvrirEtatDesLieux(c1, "SORTIE");
        renseigner(sortie, Map.of("PORTE", 5_000L));
        mvc.perform(post("/api/cite/etats-des-lieux/" + sortie + "/signature").with(gestionnaire()))
                .andExpect(jsonPath("$.cautionRestitueeFcfa").value(15_000));
        // EF-54, EF-62 : l'étudiant est averti du montant restitué (cite.caution-restituee).
        verify(kafka, times(1)).send(eq(Topics.CITE_CAUTION_RESTITUEE), eq(c1),
                argThat(message -> message.contains("\"etudiantId\":\"e1\"")
                        && message.contains("\"montantRestitueFcfa\":15000")
                        && message.contains("\"retenuesFcfa\":5000") && message.contains("\"chambre\":\"A-1\"")));

        mvc.perform(get("/api/cite/sessions/" + sessionId + "/etats-des-lieux").with(gestionnaire()))
                .andExpect(jsonPath("$[0].chambre").value("A-1"))
                .andExpect(jsonPath("$[0].entree.statut").value("SIGNE"))
                .andExpect(jsonPath("$[0].sortie.cautionRestitueeFcfa").value(15_000));
        verify(kafka, atLeastOnce()).send(anyString(), anyString(), anyString());
    }

    @Test
    void un_visiteur_non_inscrit_ne_candidate_pas() throws Exception {
        mvc.perform(get("/api/cite/sessions").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT"))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/cite/sessions")).andExpect(status().isUnauthorized());
    }

    private String candidater(String sessionId, String etudiant, String corps) throws Exception {
        String id = creer(sessionId, etudiant, corps);
        mvc.perform(multipart("/api/cite/candidatures/" + id + "/pieces")
                        .file(new MockMultipartFile("fichier", "certificat.pdf", "application/pdf", PDF))
                        .with(etudiant(etudiant)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombrePieces").value(1));
        mvc.perform(post("/api/cite/candidatures/" + id + "/depot").with(etudiant(etudiant)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("DEPOSEE"));
        return id;
    }

    private String creer(String sessionId, String etudiant, String corps) throws Exception {
        return lire(mvc.perform(post("/api/cite/sessions/" + sessionId + "/candidatures").with(etudiant(etudiant))
                        .contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etat").value("A_COMPLETER"))).get("id").asText();
    }

    private org.springframework.test.web.servlet.ResultActions attribuer(String candidature, String chambre)
            throws Exception {
        return mvc.perform(post("/api/cite/candidatures/" + candidature + "/attribution").with(gestionnaire())
                .contentType(MediaType.APPLICATION_JSON).content("{\"chambre\":\"" + chambre + "\"}"));
    }

    private String ouvrirEtatDesLieux(String candidature, String type) throws Exception {
        return lire(mvc.perform(post("/api/cite/candidatures/" + candidature + "/etats-des-lieux").with(gestionnaire())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"type\":\"" + type + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("A_FAIRE"))).get("id").asText();
    }

    /** Tous les éléments en bon état, sauf ceux de « degradations » (code → retenue). */
    private void renseigner(String etatDesLieux, Map<String, Long> degradations) throws Exception {
        JsonNode edl = lire(mvc.perform(get("/api/cite/etats-des-lieux/" + etatDesLieux).with(gestionnaire())));
        List<Map<String, Object>> elements = new java.util.ArrayList<>();
        edl.get("elements").forEach(e -> {
            String code = e.get("code").asText();
            elements.add(degradations.containsKey(code)
                    ? Map.of("code", code, "etat", "DEGRADE", "retenueFcfa", degradations.get(code))
                    : Map.of("code", code, "etat", "BON"));
        });
        mvc.perform(put("/api/cite/etats-des-lieux/" + etatDesLieux + "/elements").with(gestionnaire())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("elements", elements))))
                .andExpect(status().isOk());
    }

    private static String candidature(String matricule, boolean active, int km, String situation) {
        return """
                {"matricule":"%s","niveau":"LICENCE_2","inscriptionActive":%s,"eloignementKm":%d,"situationSociale":"%s"}"""
                .formatted(matricule, active, km, situation);
    }

    private JsonNode lire(org.springframework.test.web.servlet.ResultActions resultat) throws Exception {
        String corps = resultat.andReturn().getResponse().getContentAsString();
        assertThat(corps.toLowerCase()).doesNotContain("telephone").doesNotContain("numeromobilemoney");
        return json.readTree(corps);
    }

    private static JwtRequestPostProcessor gestionnaire() {
        return jwt().jwt(j -> j.subject("gestionnaire-1"))
                .authorities(new SimpleGrantedAuthority("ROLE_GESTIONNAIRE_CITE"));
    }

    private static JwtRequestPostProcessor etudiant(String id) {
        return jwt().jwt(j -> j.subject(id)).authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT_INSCRIT"));
    }

    /** Horloge déplaçable pour vérifier l'expiration du délai d'acceptation. */
    static class HorlogeReglable extends Clock {

        private Instant maintenant = Instant.parse("2026-12-07T08:00:00Z");

        void avancer(Duration duree) {
            maintenant = maintenant.plus(duree);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return maintenant;
        }
    }

    @TestConfiguration
    static class Configuration {

        @Bean
        @Primary
        HorlogeReglable horlogeReglable() {
            return new HorlogeReglable();
        }
    }
}
