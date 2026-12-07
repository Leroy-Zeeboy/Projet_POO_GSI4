package fr.logecampus.paiement.application;

import static org.mockito.Mockito.reset;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.paiement.domaine.ComptesBailleurs;
import fr.logecampus.paiement.domaine.ConditionsLogements;
import fr.logecampus.paiement.domaine.OperateurMobileMoney;
import fr.logecampus.paiement.infrastructure.operateur.SignatureMomo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/**
 * Base des tests d'intégration : vraie base PostgreSQL (Testcontainers), opérateur, services voisins
 * et Kafka remplacés par des doublures.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class IntegrationPaiementTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void proprietes(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        r.add("spring.datasource.username", POSTGRES::getUsername);
        r.add("spring.datasource.password", POSTGRES::getPassword);
        r.add("spring.kafka.listener.auto-startup", () -> "false");
        r.add("spring.cloud.consul.enabled", () -> "false");
        r.add("spring.cloud.consul.discovery.enabled", () -> "false");
        r.add("logecampus.momo.secret", () -> "secret-de-test");
        r.add("logecampus.paiement.relances-cron", () -> "-");
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired SignatureMomo signature;
    @Autowired JdbcClient jdbc;

    @MockitoBean OperateurMobileMoney operateur;
    @MockitoBean ConditionsLogements conditions;
    @MockitoBean ComptesBailleurs comptes;
    @MockitoBean PublicateurEvenements publicateur;

    @BeforeEach
    void reinitialiser() {
        reset(operateur, conditions, comptes, publicateur);
    }

    static JwtRequestPostProcessor utilisateur(UUID id, String role) {
        return jwt().jwt(j -> j.subject(id.toString())).authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    ResultActions payer(UUID etudiant, UUID cle, String corps) throws Exception {
        return mvc.perform(MockMvcRequestBuilders.post("/api/paiements").with(utilisateur(etudiant, "ETUDIANT"))
                .header("Idempotency-Key", cle.toString()).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    UUID idDe(ResultActions r) throws Exception {
        return UUID.fromString(json.readTree(r.andReturn().getResponse().getContentAsString()).path("id").asText());
    }

    ResultActions rappeler(String operateurChemin, String referenceOperateur, UUID referenceClient, String nature,
            long montant, String statut) throws Exception {
        String corps = json.writeValueAsString(Map.of("referenceOperateur", referenceOperateur,
                "referenceClient", referenceClient.toString(), "nature", nature, "montantFcfa", montant,
                "statut", statut));
        return mvc.perform(MockMvcRequestBuilders.post("/api/paiements/callback/" + operateurChemin)
                .header("X-Momo-Signature", signature.signer(corps))
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    @SuppressWarnings("unchecked")
    java.util.Map<String, Object> payloadPublie(String topic) {
        return org.mockito.Mockito.mockingDetails(publicateur).getInvocations().stream()
                .filter(i -> i.getArguments().length > 2 && topic.equals(i.getArguments()[0]))
                .map(i -> (java.util.Map<String, Object>) i.getArguments()[2])
                .reduce((a, b) -> b).orElseThrow();
    }

    long publications(String topic) {
        return org.mockito.Mockito.mockingDetails(publicateur).getInvocations().stream()
                .filter(i -> i.getArguments().length > 0 && topic.equals(i.getArguments()[0])).count();
    }

}
