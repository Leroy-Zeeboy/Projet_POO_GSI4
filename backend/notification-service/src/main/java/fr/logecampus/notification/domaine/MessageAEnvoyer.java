package fr.logecampus.notification.domaine;

/**
 * Tâche d'envoi déposée dans la file RabbitMQ « notifications.envoi ».
 * Ne contient que l'identifiant du destinataire : les coordonnées sont lues au moment de l'envoi
 * et ne transitent jamais dans la file (RG-02).
 */
public record MessageAEnvoyer(String notificationId, String destinataireId, Canal canal, String titre,
        String message) {
}
