package fr.logecampus.notification.domaine;

import java.util.List;

/** Centre de notifications de chaque utilisateur (Redis en infrastructure). */
public interface CentreNotifications {

    /** Ajoute la notification ; sans effet si son identifiant existe déjà (idempotence). */
    void ajouter(Notification notification);

    /** Plus récentes d'abord. */
    List<Notification> lister(String destinataireId, int limite);

    /** @return faux si la notification n'appartient pas au destinataire */
    boolean marquerLue(String destinataireId, String notificationId);

    void toutMarquerLu(String destinataireId);
}
