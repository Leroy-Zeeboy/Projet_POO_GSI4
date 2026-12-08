package fr.logecampus.notification.domaine;

/** Idempotence des consommateurs Kafka : un eventId déjà traité est ignoré. */
public interface EvenementsTraites {

    boolean dejaTraite(String eventId);

    void marquer(String eventId);
}
