package fr.logecampus.bail.application;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import java.util.Arrays;
import java.util.UUID;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import fr.logecampus.bail.domaine.port.CatalogueLogements;
import fr.logecampus.bail.domaine.port.PublicationEvenements;
import fr.logecampus.bail.domaine.port.StockagePhotos;
import fr.logecampus.bail.domaine.port.VerificationOtp;

/**
 * Base des tests d'intégration : PostgreSQL réel (Testcontainers), intégrations externes simulées
 * (Kafka, MinIO, appels Feign), Consul, écouteurs Kafka et tâche d'expiration coupés.
 */
@SpringBootTest(properties = {
        "spring.cloud.consul.enabled=false",
        "spring.cloud.consul.discovery.enabled=false",
        "spring.kafka.listener.auto-startup=false",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "logecampus.reservation.verification-expiration=PT10000H",
        "logecampus.etats-des-lieux.photos-max=2"})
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
    protected StockagePhotos stockage;

    @MockitoBean
    protected CatalogueLogements catalogue;

    @MockitoBean
    protected VerificationOtp otp;

    protected static JwtRequestPostProcessor utilisateur(UUID id, String... roles) {
        return jwt().jwt(j -> j.subject(id.toString()).claim("name", "Awa Ngono"))
                .authorities(Arrays.stream(roles)
                        .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r)).toList());
    }
}
