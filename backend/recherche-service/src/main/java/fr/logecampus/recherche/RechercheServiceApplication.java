package fr.logecampus.recherche;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** recherche-service — Catalogue public et recherche, en lecture seule, alimenté par Kafka. Propriétaire : Gildas. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
public class RechercheServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RechercheServiceApplication.class, args);
    }
}
