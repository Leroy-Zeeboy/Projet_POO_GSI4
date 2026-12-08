package fr.logecampus.cite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** cite-service — Sessions, candidatures, classement, attribution, états des lieux de cité. Propriétaire : Abigaël. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
public class CiteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CiteServiceApplication.class, args);
    }
}
