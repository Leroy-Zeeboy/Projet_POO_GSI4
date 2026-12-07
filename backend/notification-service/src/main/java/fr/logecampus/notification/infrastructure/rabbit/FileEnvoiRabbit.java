package fr.logecampus.notification.infrastructure.rabbit;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.FileEnvoi;
import fr.logecampus.notification.domaine.MessageAEnvoyer;

@Component
class FileEnvoiRabbit implements FileEnvoi {

    private final RabbitTemplate rabbit;

    FileEnvoiRabbit(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    @Override
    public void deposer(MessageAEnvoyer message) {
        rabbit.convertAndSend(ConfigurationRabbit.ECHANGE, ConfigurationRabbit.FILE_ENVOI, message);
    }
}
