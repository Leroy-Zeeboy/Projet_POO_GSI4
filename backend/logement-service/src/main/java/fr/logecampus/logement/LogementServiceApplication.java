package fr.logecampus.logement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/** logement-service — Biens, photos, équipements, disponibilité, favoris. Propriétaire : Georges. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
@EnableFeignClients
public class LogementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogementServiceApplication.class, args);
    }
}
