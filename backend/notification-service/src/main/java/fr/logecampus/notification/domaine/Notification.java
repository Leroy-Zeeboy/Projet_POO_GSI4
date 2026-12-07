package fr.logecampus.notification.domaine;

import java.time.Instant;
import java.util.Objects;

/** Notification du centre de notifications (EF-63). Aucun numéro de téléphone dans le texte (RG-02). */
public record Notification(String id, String destinataireId, TypeNotification type, String titre, String message,
        Instant date, boolean lue) {

    public Notification {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(destinataireId, "destinataireId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(titre, "titre");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(date, "date");
    }

    public Notification marquerLue() {
        return new Notification(id, destinataireId, type, titre, message, date, true);
    }
}
