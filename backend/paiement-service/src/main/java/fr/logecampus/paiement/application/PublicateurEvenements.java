package fr.logecampus.paiement.application;

import java.util.Map;

/** Publication des événements métier (enveloppe commune, topics de documentation/evenements.md). */
public interface PublicateurEvenements {

    /** Publié seulement si la transaction en cours est validée ; la clé garde l'ordre par agrégat. */
    void publier(String topic, String cle, Map<String, Object> payload);
}
