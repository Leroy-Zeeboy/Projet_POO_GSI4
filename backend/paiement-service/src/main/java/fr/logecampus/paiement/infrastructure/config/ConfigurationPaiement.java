package fr.logecampus.paiement.infrastructure.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import fr.logecampus.paiement.application.ProprietesPaiement;
import fr.logecampus.paiement.infrastructure.operateur.ProprietesMomo;

@Configuration
@EnableScheduling
@EnableFeignClients(basePackages = "fr.logecampus.paiement.infrastructure.client")
@EnableConfigurationProperties({ProprietesPaiement.class, ProprietesMomo.class})
public class ConfigurationPaiement {

    @Bean
    Clock horloge() {
        return Clock.systemUTC();
    }
}
