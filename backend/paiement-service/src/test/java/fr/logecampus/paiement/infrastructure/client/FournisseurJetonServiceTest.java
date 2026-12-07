package fr.logecampus.paiement.infrastructure.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.sun.net.httpserver.HttpServer;

/** Jeton « client credentials » pour les appels /interne/** (RG-10 : coordonnées de retrait). */
class FournisseurJetonServiceTest {

    private HttpServer keycloak;
    private final AtomicInteger appels = new AtomicInteger();
    private final AtomicReference<String> dernierCorps = new AtomicReference<>();
    private volatile String reponse = "{\"access_token\":\"jeton-1\",\"expires_in\":300}";

    @BeforeEach
    void demarrer() throws IOException {
        keycloak = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        keycloak.createContext("/token", echange -> {
            appels.incrementAndGet();
            dernierCorps.set(new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] octets = reponse.getBytes(StandardCharsets.UTF_8);
            echange.getResponseHeaders().add("Content-Type", "application/json");
            echange.sendResponseHeaders(200, octets.length);
            echange.getResponseBody().write(octets);
            echange.close();
        });
        keycloak.start();
    }

    @AfterEach
    void arreter() {
        keycloak.stop(0);
        SecurityContextHolder.clearContext();
    }

    private String url() {
        return "http://127.0.0.1:" + keycloak.getAddress().getPort() + "/token";
    }

    @Test
    void obtientUnJetonClientCredentialsAvecLeCompteDeService() {
        var fournisseur = new FournisseurJetonService(url(), "paiement-service", "secret", Clock.systemUTC());

        assertThat(fournisseur.jeton()).contains("jeton-1");
        assertThat(dernierCorps.get())
                .contains("grant_type=client_credentials")
                .contains("client_id=paiement-service")
                .contains("client_secret=secret");
    }

    @Test
    void reutiliseLeJetonJusquaSonExpirationPuisLeRenouvelle() {
        var horloge = new HorlogeReglable(Instant.parse("2026-12-07T10:00:00Z"));
        var fournisseur = new FournisseurJetonService(url(), "paiement-service", "secret", horloge);

        fournisseur.jeton();
        horloge.avancer(Duration.ofSeconds(200));
        fournisseur.jeton();
        assertThat(appels.get()).isEqualTo(1);

        reponse = "{\"access_token\":\"jeton-2\",\"expires_in\":300}";
        horloge.avancer(Duration.ofSeconds(80)); // 280 s : dans la marge de 30 s avant expiration
        assertThat(fournisseur.jeton()).contains("jeton-2");
        assertThat(appels.get()).isEqualTo(2);
    }

    @Test
    void sansCompteDeServiceRelaieLeJetonDeLUtilisateur() {
        Jwt jwt = Jwt.withTokenValue("jeton-utilisateur").header("alg", "none").claim("sub", "u").build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        var fournisseur = new FournisseurJetonService(url(), "", "", Clock.systemUTC());

        assertThat(fournisseur.jeton()).contains("jeton-utilisateur");
        assertThat(appels.get()).isZero();
    }

    @Test
    void sansCompteDeServiceNiUtilisateurAucunJeton() {
        var fournisseur = new FournisseurJetonService(url(), "", "", Clock.systemUTC());

        assertThat(fournisseur.jeton()).isEmpty();
    }

    @Test
    void echoueSiKeycloakNeRenvoiePasDeJeton() {
        reponse = "{\"error\":\"unauthorized_client\"}";
        var fournisseur = new FournisseurJetonService(url(), "paiement-service", "secret", Clock.systemUTC());

        assertThatThrownBy(fournisseur::jeton).isInstanceOf(IllegalStateException.class);
    }

    private static final class HorlogeReglable extends Clock {
        private Instant maintenant;

        HorlogeReglable(Instant depart) {
            this.maintenant = depart;
        }

        void avancer(Duration duree) {
            maintenant = maintenant.plus(duree);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return maintenant;
        }
    }
}
