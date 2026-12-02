package fr.logecampus.maintenance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/** maintenance-service — Incidents (signalement, statuts, confirmation). Propriétaire : Bertrand. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
@EnableFeignClients
public class MaintenanceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MaintenanceServiceApplication.class, args);
    }
}
