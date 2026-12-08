package fr.logecampus.notification.domaine;

/** Dépôt d'une tâche dans la file RabbitMQ « notifications.envoi ». */
public interface FileEnvoi {

    void deposer(MessageAEnvoyer message);
}
