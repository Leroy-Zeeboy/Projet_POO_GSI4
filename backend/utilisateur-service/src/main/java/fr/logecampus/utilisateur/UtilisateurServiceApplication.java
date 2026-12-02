package fr.logecampus.utilisateur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** utilisateur-service — Bailleurs, pièces, validation ; profil étudiant, statut inscrit ; OTP. Propriétaire : Georges. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
public class UtilisateurServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UtilisateurServiceApplication.class, args);
    }
}
