package fr.logecampus.paiement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** paiement-service — Paiements, quittances, grand livre, soldes virtuels, retraits, échéancier des loyers. Propriétaire : Gildas. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
public class PaiementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaiementServiceApplication.class, args);
    }
}
