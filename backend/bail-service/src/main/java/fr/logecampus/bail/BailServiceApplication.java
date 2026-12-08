package fr.logecampus.bail;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** bail-service — Visites, dossiers, réservations, baux, états des lieux des logements privés. Propriétaire : Georges. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
public class BailServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BailServiceApplication.class, args);
    }
}
