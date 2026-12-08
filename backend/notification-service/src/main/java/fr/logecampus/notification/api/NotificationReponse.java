package fr.logecampus.notification.api;

import java.time.Instant;

import fr.logecampus.notification.domaine.Notification;
import fr.logecampus.notification.domaine.TypeNotification;

/** Ligne du centre de notifications (E16). */
public record NotificationReponse(String id, TypeNotification type, String titre, String message, Instant date,
        boolean lue) {

    static NotificationReponse depuis(Notification n) {
        return new NotificationReponse(n.id(), n.type(), n.titre(), n.message(), n.date(), n.lue());
    }
}
