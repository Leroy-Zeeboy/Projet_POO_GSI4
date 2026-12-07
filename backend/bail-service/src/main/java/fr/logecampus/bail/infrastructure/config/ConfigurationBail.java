package fr.logecampus.bail.infrastructure.config;

import java.time.Clock;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;

/** Horloge UTC, tâches planifiées, clients Feign relayant le jeton de l'appelant vers /interne/**. */
@Configuration
@EnableScheduling
@EnableFeignClients(basePackages = "fr.logecampus.bail.infrastructure.externe")
class ConfigurationBail {

    @Bean
    Clock horlogeUtc() {
        return Clock.systemUTC();
    }

    @Bean
    RequestInterceptor relaisJeton() {
        return modele -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributs) {
                String jeton = attributs.getRequest().getHeader("Authorization");
                if (jeton != null) {
                    modele.header("Authorization", jeton);
                }
            }
        };
    }
}
