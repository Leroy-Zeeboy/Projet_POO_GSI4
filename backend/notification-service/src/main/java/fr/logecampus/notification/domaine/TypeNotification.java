package fr.logecampus.notification.domaine;

/** Types d'événement sur lesquels l'utilisateur règle ses préférences (EF-63). */
public enum TypeNotification {
    COMPTE,
    INSCRIPTION,
    PAIEMENT,
    VISITE,
    DOSSIER,
    RESERVATION,
    BAIL,
    LOYER,
    RETRAIT,
    INCIDENT,
    CITE,
    /** EF-24 : nouvelle annonce correspondant à une alerte. */
    ALERTE
}
