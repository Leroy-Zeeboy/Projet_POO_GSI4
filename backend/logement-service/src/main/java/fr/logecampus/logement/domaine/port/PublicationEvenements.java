package fr.logecampus.logement.domaine.port;

/** Publication d'un événement métier dans l'enveloppe commune (documentation/evenements.md). */
public interface PublicationEvenements {

    void publier(String topic, String cle, Object payload);
}
