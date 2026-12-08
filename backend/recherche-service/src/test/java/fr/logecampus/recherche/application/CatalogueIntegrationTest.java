package fr.logecampus.recherche.application;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.elasticsearch.ElasticsearchContainer;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.recherche.infrastructure.IndexAnnonces;

/** Index alimenté par les événements, catalogue public verrouillé, filtres et compteur (EF-01, EF-17 à 19, 22, 23). */
@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CatalogueIntegrationTest {

    static final ElasticsearchContainer ES = new ElasticsearchContainer(
            "docker.elastic.co/elasticsearch/elasticsearch:8.15.3")
            .withEnv("xpack.security.enabled", "false")
            .withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m");

    static {
        ES.start();
    }

    @DynamicPropertySource
    static void proprietes(DynamicPropertyRegistry r) {
        r.add("spring.elasticsearch.uris", () -> "http://" + ES.getHttpHostAddress());
        r.add("spring.kafka.listener.auto-startup", () -> "false");
        r.add("spring.cloud.consul.enabled", () -> "false");
        r.add("spring.cloud.consul.discovery.enabled", () -> "false");
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ServiceIndexation indexation;
    @Autowired IndexAnnonces index;

    final String studioYaounde = UUID.randomUUID().toString();
    final String chambreYaounde = UUID.randomUUID().toString();
    final String chambreDouala = UUID.randomUUID().toString();
    final String archivee = UUID.randomUUID().toString();
    final String duSuspendu = UUID.randomUUID().toString();
    final String bailleurSuspendu = UUID.randomUUID().toString();

    private void evenement(String type, String payload) throws Exception {
        indexation.recevoir(json.readTree("{\"eventId\":\"" + UUID.randomUUID() + "\",\"type\":\"" + type
                + "\",\"version\":1,\"occurredAt\":\"2026-12-07T08:00:00Z\",\"payload\":" + payload + "}"));
    }

    private String annonce(String id, String bailleur, String type, String campus, int distance, long loyer,
            String extra) {
        return "{\"logementId\":\"" + id + "\",\"bailleurId\":\"" + bailleur + "\",\"titre\":\"Logement " + id
                + "\",\"type\":\"" + type + "\",\"campus\":\"" + campus + "\",\"distanceMinutes\":" + distance
                + ",\"loyerMensuelFcfa\":" + loyer + ",\"verifie\":true,\"placesRestantes\":1" + extra + "}";
    }

    @BeforeAll
    void alimenter() throws Exception {
        String b = UUID.randomUUID().toString();
        evenement("annonce.publiee", annonce(studioYaounde, b, "STUDIO", "YAOUNDE_1", 10, 40_000,
                ",\"equipements\":[\"PARKING\",\"GARDIEN\"],\"latitude\":3.86,\"longitude\":11.5"));
        evenement("annonce.publiee", annonce(chambreYaounde, b, "CHAMBRE", "YAOUNDE_1", 5, 25_000,
                ",\"equipements\":[\"GARDIEN\"]"));
        evenement("annonce.publiee", annonce(chambreDouala, b, "CHAMBRE", "DOUALA", 15, 20_000, ""));
        evenement("annonce.publiee", annonce(archivee, b, "CHAMBRE", "YAOUNDE_1", 3, 15_000, ""));
        evenement("annonce.statut-change", "{\"logementId\":\"" + archivee + "\",\"statut\":\"ARCHIVEE\"}");
        evenement("annonce.publiee", annonce(duSuspendu, bailleurSuspendu, "CHAMBRE", "YAOUNDE_1", 2, 10_000, ""));
        evenement("bailleur.suspendu", "{\"bailleurId\":\"" + bailleurSuspendu + "\",\"motif\":\"test\"}");
        // Mise à jour du loyer : le statut est conservé.
        evenement("annonce.modifiee", annonce(chambreYaounde, b, "CHAMBRE", "YAOUNDE_1", 5, 26_000,
                ",\"equipements\":[\"GARDIEN\"]"));
        index.rafraichir();
    }

    @Test
    void le_catalogue_public_ne_montre_que_les_champs_publics_et_les_annonces_visibles() throws Exception {
        mvc.perform(get("/api/catalogue/logements").param("campus", "YAOUNDE_1").param("tri", "PRIX_DECROISSANT"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "max-age=60, public"))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].logementId").value(studioYaounde))
                .andExpect(jsonPath("$.elements[0].loyerAnnuelFcfa").value(480_000))
                .andExpect(jsonPath("$.elements[0].equipements").doesNotExist())
                .andExpect(jsonPath("$.elements[0].position").doesNotExist())
                .andExpect(jsonPath("$.elements[0].bailleurId").doesNotExist())
                .andExpect(jsonPath("$.elements[0].adresse").doesNotExist())
                .andExpect(jsonPath("$.elements[0].cautionFcfa").doesNotExist());
    }

    @Test
    void filtres_type_budget_annuel_et_tri_par_prix() throws Exception {
        mvc.perform(get("/api/catalogue/logements").param("type", "CHAMBRE").param("budgetMax", "312000")
                .param("periode", "ANNEE").param("tri", "PRIX_CROISSANT"))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.elements[0].logementId").value(chambreDouala))
                .andExpect(jsonPath("$.elements[1].loyerMensuelFcfa").value(26_000));
    }

    @Test
    void aucun_resultat_donne_des_conseils() throws Exception {
        mvc.perform(get("/api/catalogue/logements").param("budgetMax", "1000"))
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.conseils[0]").value("AUGMENTER_BUDGET"));
    }

    @Test
    void une_annonce_archivee_ou_d_un_bailleur_suspendu_est_absente() throws Exception {
        mvc.perform(get("/api/catalogue/logements/" + archivee)).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalogue/logements/" + duSuspendu)).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalogue/logements/" + chambreDouala)).andExpect(status().isOk());
    }

    @Test
    void le_compteur_par_campus() throws Exception {
        mvc.perform(get("/api/catalogue/campus"))
                .andExpect(jsonPath("$[0].code").value("YAOUNDE_1"))
                .andExpect(jsonPath("$[0].nombreAnnonces").value(2))
                .andExpect(jsonPath("$[1].nombreAnnonces").value(1));
    }

    @Test
    void la_recherche_des_inscrits_filtre_par_equipements_et_donne_la_carte() throws Exception {
        mvc.perform(get("/api/catalogue/inscrits/logements").param("equipements", "PARKING,GARDIEN"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/catalogue/inscrits/logements").with(jwt()
                        .authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT"))))
                .andExpect(status().isForbidden());
        var inscrit = jwt().authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT_INSCRIT"));
        mvc.perform(get("/api/catalogue/inscrits/logements").param("equipements", "PARKING,GARDIEN").with(inscrit))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.elements[0].equipements.length()").value(2))
                .andExpect(jsonPath("$.elements[0].position.latitude").value(3.86));
        mvc.perform(get("/api/catalogue/inscrits/carte").param("campus", "YAOUNDE_1").with(inscrit))
                .andExpect(jsonPath("$.points.length()").value(1))
                .andExpect(jsonPath("$.tronque").value(false));
    }

    @Test
    void un_evenement_rejoue_est_ignore() throws Exception {
        String id = UUID.randomUUID().toString();
        String enveloppe = "{\"eventId\":\"" + UUID.randomUUID() + "\",\"type\":\"annonce.statut-change\",\"version\":1,"
                + "\"occurredAt\":\"2026-12-07T08:00:00Z\",\"payload\":{\"logementId\":\"" + chambreDouala
                + "\",\"statut\":\"RESERVEE\"}}";
        indexation.recevoir(json.readTree(enveloppe));
        index.rafraichir();
        evenement("annonce.statut-change", "{\"logementId\":\"" + chambreDouala + "\",\"statut\":\"PUBLIEE\"}");
        index.rafraichir();
        indexation.recevoir(json.readTree(enveloppe));
        index.rafraichir();
        mvc.perform(get("/api/catalogue/logements/" + chambreDouala)).andExpect(status().isOk());
        mvc.perform(get("/api/catalogue/logements/" + id)).andExpect(status().isNotFound());
    }
}
