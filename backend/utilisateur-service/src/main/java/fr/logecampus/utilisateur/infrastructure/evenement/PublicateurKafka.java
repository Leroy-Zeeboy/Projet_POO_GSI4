package fr.logecampus.utilisateur.infrastructure.evenement;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Evenement;
import fr.logecampus.utilisateur.domaine.port.PublicationEvenements;

/**
 * Publie dans l'enveloppe commune, clé = identifiant de l'agrégat. L'envoi suit la validation de la
 * transaction : un changement annulé ne produit aucun événement.
 */
@Component
class PublicateurKafka implements PublicationEvenements {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    PublicateurKafka(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @Override
    public void publier(String topic, String cle, Object payload) {
        String message;
        try {
            message = json.writeValueAsString(Evenement.nouveau(topic, 1, payload));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Événement " + topic + " impossible à sérialiser", e);
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    kafka.send(topic, cle, message);
                }
            });
        } else {
            kafka.send(topic, cle, message);
        }
    }
}
