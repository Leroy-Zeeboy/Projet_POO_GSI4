package fr.logecampus.notification.infrastructure.rabbit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import fr.logecampus.notification.application.EnvoiNotifications;
import fr.logecampus.notification.domaine.Canal;
import fr.logecampus.notification.domaine.MessageAEnvoyer;

/** notifications.envoi : 3 tentatives puis file d'erreurs (architecture.md, 2.3), sur un RabbitMQ réel. */
@SpringBootTest(classes = {ConfigurationRabbit.class, FileEnvoiRabbit.class, ConsommateurEnvoi.class},
        properties = {
                "spring.rabbitmq.listener.simple.default-requeue-rejected=false",
                "spring.rabbitmq.listener.simple.retry.enabled=true",
                "spring.rabbitmq.listener.simple.retry.max-attempts=3",
                "spring.rabbitmq.listener.simple.retry.initial-interval=100ms"})
@ImportAutoConfiguration({RabbitAutoConfiguration.class, JacksonAutoConfiguration.class})
@Testcontainers
class FileEnvoiDlqTest {

    @Container
    static GenericContainer<?> rabbit = new GenericContainer<>("rabbitmq:3.13-alpine")
            .withExposedPorts(5672)
            .waitingFor(Wait.forLogMessage(".*Server startup complete.*", 1));

    @DynamicPropertySource
    static void rabbit(DynamicPropertyRegistry registre) {
        registre.add("spring.rabbitmq.host", rabbit::getHost);
        registre.add("spring.rabbitmq.port", () -> rabbit.getMappedPort(5672));
        registre.add("spring.rabbitmq.username", () -> "guest");
        registre.add("spring.rabbitmq.password", () -> "guest");
    }

    @MockitoBean
    EnvoiNotifications envoi;

    @Autowired
    FileEnvoiRabbit file;

    @Autowired
    RabbitTemplate rabbitTemplate;

    @Test
    void un_message_toujours_en_echec_finit_dans_la_file_d_erreurs_apres_3_tentatives() {
        doThrow(new IllegalStateException("SMTP indisponible")).when(envoi).envoyer(any());

        file.deposer(new MessageAEnvoyer("n-1", "u-1", Canal.EMAIL, "Titre", "Texte"));

        verify(envoi, timeout(10_000).times(3)).envoyer(any());
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            Message erreur = rabbitTemplate.receive(ConfigurationRabbit.FILE_ERREURS);
            assertThat(erreur).isNotNull();
            assertThat(new String(erreur.getBody())).contains("n-1").doesNotContain("@");
        });
    }

    @Test
    void un_message_envoye_n_est_consomme_qu_une_fois() {
        file.deposer(new MessageAEnvoyer("n-2", "u-2", Canal.PUSH, "Titre", "Texte"));

        verify(envoi, timeout(10_000).times(1)).envoyer(new MessageAEnvoyer("n-2", "u-2", Canal.PUSH, "Titre", "Texte"));
    }
}
