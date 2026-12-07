package fr.logecampus.logement.infrastructure.config;

import java.time.Clock;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Horloge UTC, file RabbitMQ des photos, jeton relayé par les clients Feign (activés sur l'application) : le jeton de l'appelant. */
@Configuration
class ConfigurationLogement {

    static final String FILE_PHOTOS = "photos.redimensionnement";

    @Bean
    Clock horloge() {
        return Clock.systemUTC();
    }

    @Bean
    Queue filePhotos() {
        return new Queue(FILE_PHOTOS, true);
    }

    /** Les chemins /interne/** exigent un jeton : celui de l'utilisateur en cours est relayé. */
    @Bean
    RequestInterceptor relaisJeton() {
        return modele -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributs) {
                HttpServletRequest requete = attributs.getRequest();
                String jeton = requete.getHeader("Authorization");
                if (jeton != null) {
                    modele.header("Authorization", jeton);
                }
            }
        };
    }
}
