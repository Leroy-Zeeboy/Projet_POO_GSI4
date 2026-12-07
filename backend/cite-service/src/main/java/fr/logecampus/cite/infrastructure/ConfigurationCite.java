package fr.logecampus.cite.infrastructure;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import fr.logecampus.cite.application.ParametresCite;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(ParametresCite.class)
class ConfigurationCite {

    /** Horloge UTC (dates stockées en UTC) ; remplaçable dans les tests. */
    @Bean
    Clock horloge() {
        return Clock.systemUTC();
    }
}
