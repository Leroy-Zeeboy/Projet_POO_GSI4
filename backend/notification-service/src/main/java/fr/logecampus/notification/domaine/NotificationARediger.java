package fr.logecampus.notification.domaine;

/** Résultat de la rédaction d'un événement : un destinataire et son texte. */
public record NotificationARediger(String destinataireId, TypeNotification type, String titre, String message) {
}
