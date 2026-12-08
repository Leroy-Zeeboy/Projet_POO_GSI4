package fr.logecampus.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Décisions d'accès de la passerelle (architecture.md, 2.1). Aucun service n'est démarré :
 * une requête autorisée aboutit à 503 (aucune instance), jamais à 401 ou 403.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.cloud.consul.enabled=false",
        "spring.cloud.consul.discovery.enabled=false",
        "spring.cloud.discovery.enabled=false"})
@AutoConfigureWebTestClient
class SecuriteGatewayTest {

    @Autowired
    WebTestClient client;

    @MockitoBean
    ReactiveJwtDecoder jwtDecoder;

    private static SimpleGrantedAuthority role(String role) {
        return new SimpleGrantedAuthority("ROLE_" + role);
    }

    private int statut(WebTestClient c, String chemin) {
        return c.get().uri(chemin).exchange().returnResult(String.class).getStatus().value();
    }

    @Test
    void catalogue_public_sans_jeton() {
        assertThat(statut(client, "/api/catalogue/logements")).isNotIn(401, 403);
    }

    @Test
    void espace_inscrits_du_catalogue_exige_le_role() {
        assertThat(statut(client, "/api/catalogue/inscrits/logements")).isEqualTo(401);
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("ETUDIANT"))),
                "/api/catalogue/inscrits/logements")).isEqualTo(403);
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("ETUDIANT_INSCRIT"))),
                "/api/catalogue/inscrits/logements")).isNotIn(401, 403);
    }

    @Test
    void rappel_operateur_public_mais_pas_le_reste_des_paiements() {
        int rappel = client.post().uri("/api/paiements/callback/mtn").exchange()
                .returnResult(String.class).getStatus().value();
        assertThat(rappel).isNotIn(401, 403);
        assertThat(statut(client, "/api/paiements")).isEqualTo(401);
    }

    @Test
    void routes_internes_jamais_exposees() {
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("ADMIN"))), "/interne/baux/actif"))
                .isEqualTo(403);
    }

    @Test
    void soldes_et_retraits_reserves_au_bailleur() {
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("ETUDIANT_INSCRIT"))), "/api/soldes/moi"))
                .isEqualTo(403);
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("BAILLEUR"))), "/api/soldes/moi"))
                .isNotIn(401, 403);
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("BAILLEUR"))), "/api/soldes/collecte"))
                .isEqualTo(403);
    }

    @Test
    void incidents_et_cite() {
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("ETUDIANT"))), "/api/incidents/miens"))
                .isNotIn(401, 403);
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("BAILLEUR"))), "/api/cite/sessions"))
                .isEqualTo(403);
    }

    @Test
    void l_administrateur_atteint_la_moderation_et_les_indicateurs() {
        // A01 à A04 (EF-56 à EF-60) : sans ces règles, les écrans d'administration seraient refusés à la passerelle.
        WebTestClient admin = client.mutateWith(mockJwt().authorities(role("ADMIN")));
        for (String chemin : java.util.List.of("/api/logements/signalees", "/api/logements/stats",
                "/api/logements/avis/signales", "/api/baux/stats", "/api/comptes/bailleurs", "/api/soldes/collecte",
                "/api/incidents/indicateurs")) {
            assertThat(statut(admin, chemin)).as(chemin).isNotIn(401, 403);
        }
        assertThat(statut(client.mutateWith(mockJwt().authorities(role("ETUDIANT"))), "/api/logements/stats"))
                .isEqualTo(403);
    }

    @Test
    void creation_de_compte_publique_le_reste_des_comptes_protege() {
        // C01 : on crée son compte sans être connecté ; tout le reste de /api/comptes exige un jeton.
        int inscription = client.post().uri("/api/comptes/inscription").exchange()
                .returnResult(String.class).getStatus().value();
        assertThat(inscription).isNotIn(401, 403);
        assertThat(statut(client, "/api/comptes/inscription")).isIn(401, 403);
        assertThat(statut(client, "/api/comptes/etudiants/moi")).isEqualTo(401);
    }

    @Test
    void chemin_inconnu_refuse() {
        assertThat(statut(client.mutateWith(mockJwt()), "/api/inconnu")).isEqualTo(403);
    }

    @Test
    void en_tetes_de_securite() {
        client.get().uri("/api/catalogue/logements").exchange()
                .expectHeader().valueEquals("X-Content-Type-Options", "nosniff")
                .expectHeader().valueEquals("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
    }

    @Test
    void roles_lus_dans_realm_access() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("realm_access", Map.of("roles", List.of("BAILLEUR"))).build();
        assertThat(SecuriteGatewayConfig.rolesDuRoyaume(jwt)).extracting(Object::toString).containsExactly("ROLE_BAILLEUR");
    }
}
