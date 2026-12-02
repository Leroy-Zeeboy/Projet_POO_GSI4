package cm.voyagecam.gateway.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockJwt;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.config.enabled=false"})
@AutoConfigureWebTestClient
class GatewaySecurityTest {

    @Autowired private WebTestClient webTestClient;
    @MockitoBean private ReactiveJwtDecoder jwtDecoder;

    @Test
    void convertit_roles_keycloak_en_granted_authorities() {
        KeycloakRoleConverter conv = new KeycloakRoleConverter();
        Jwt jwtValid = Jwt.withTokenValue("tok").header("alg", "RS256")
                .claim("realm_access", Map.of("roles", List.of("VOYAGEUR", "CONTROLEUR")))
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();
        assertThat(conv.convert(jwtValid)).extracting("authority")
                .containsExactly("ROLE_VOYAGEUR", "ROLE_CONTROLEUR");

        Jwt jwtVide = Jwt.withTokenValue("tok").header("alg", "RS256")
                .claim("sub", "u1").issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();
        assertThat(conv.convert(jwtVide)).isEmpty();

        Jwt jwtSansRoles = Jwt.withTokenValue("tok").header("alg", "RS256")
                .claim("realm_access", Map.of("autre", "x")).issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();
        assertThat(conv.convert(jwtSansRoles)).isEmpty();
    }

    @Test
    void protege_routes_privees_et_verifie_roles() {
        webTestClient.post().uri("/api/v1/reservations")
                .exchange()
                .expectStatus().isUnauthorized();

        webTestClient.mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("ROLE_VOYAGEUR")))
                .post().uri("/api/v1/agences")
                .exchange()
                .expectStatus().isForbidden();

        webTestClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }
}
