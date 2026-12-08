package fr.logecampus.utilisateur.infrastructure.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Horloge UTC injectée (dates stockées en UTC, testables). */
@Configuration
@EnableScheduling
class ConfigurationUtilisateur {

    @Bean
    Clock horloge() {
        return Clock.systemUTC();
    }
}
