package fr.logecampus.utilisateur.application;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import java.util.UUID;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import fr.logecampus.utilisateur.domaine.port.AttributionRoles;
import fr.logecampus.utilisateur.domaine.port.EnvoiOtp;
import fr.logecampus.utilisateur.domaine.port.PublicationEvenements;
import fr.logecampus.utilisateur.domaine.port.StockagePieces;

/**
 * Base des tests d'intégration : PostgreSQL réel (Testcontainers), intégrations externes simulées
 * (Kafka, MinIO, SMS/e-mail, Keycloak), Consul et écouteurs Kafka coupés.
 */
@SpringBootTest(properties = {
        "spring.cloud.consul.enabled=false",
        "spring.cloud.consul.discovery.enabled=false",
        "spring.kafka.listener.auto-startup=false",
        "logecampus.otp.essais=2"})
@AutoConfigureMockMvc
public abstract class TestIntegration {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void baseDeDonnees(DynamicPropertyRegistry registre) {
        registre.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registre.add("spring.datasource.username", POSTGRES::getUsername);
        registre.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @MockitoBean
    protected PublicationEvenements evenements;

    @MockitoBean
    protected StockagePieces stockage;

    @MockitoBean
    protected EnvoiOtp envoiOtp;

    @MockitoBean
    protected AttributionRoles roles;

    @MockitoBean
    protected fr.logecampus.utilisateur.domaine.port.AnnuaireIdentites annuaire;

    protected static JwtRequestPostProcessor utilisateur(UUID id, String... roles) {
        return jwt().jwt(j -> j.subject(id.toString()).claim("name", "Utilisateur de test")
                        .claim("email", "test@logecampus.cm").claim("phone_number", "699000111"))
                .authorities(java.util.Arrays.stream(roles)
                        .map(r -> (org.springframework.security.core.GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                        .toList());
    }
}
