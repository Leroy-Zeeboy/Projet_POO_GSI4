package fr.logecampus.notification.infrastructure.rabbit;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.application.EnvoiNotifications;
import fr.logecampus.notification.domaine.MessageAEnvoyer;

/** Consomme « notifications.envoi » ; une exception déclenche les nouvelles tentatives puis la DLQ. */
@Component
class ConsommateurEnvoi {

    private final EnvoiNotifications envoi;

    ConsommateurEnvoi(EnvoiNotifications envoi) {
        this.envoi = envoi;
    }

    @RabbitListener(queues = ConfigurationRabbit.FILE_ENVOI)
    void recevoir(MessageAEnvoyer message) {
        envoi.envoyer(message);
    }
}
