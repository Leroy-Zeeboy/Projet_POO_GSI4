package fr.logecampus.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** notification-service — SMS, push, e-mail, préférences. Propriétaire : Bertrand. */
@SpringBootApplication(scanBasePackages = "fr.logecampus")
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
