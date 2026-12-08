package fr.logecampus.paiement.infrastructure.kafka;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Evenement;
import fr.logecampus.paiement.application.PublicateurEvenements;

/** Publie l'enveloppe commune en JSON, après la validation de la transaction. */
@Component
public class PublicateurKafka implements PublicateurEvenements {

    private static final Logger LOG = LoggerFactory.getLogger(PublicateurKafka.class);
    private static final int VERSION = 1;

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public PublicateurKafka(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @Override
    public void publier(String topic, String cle, Map<String, Object> payload) {
        Evenement<Map<String, Object>> evenement = Evenement.nouveau(topic, VERSION, payload);
        String message;
        try {
            message = json.writeValueAsString(evenement);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Événement " + topic + " impossible à sérialiser", e);
        }
        Runnable envoi = () -> kafka.send(topic, cle, message).whenComplete((r, erreur) -> {
            if (erreur != null) {
                LOG.error("Publication {} {} échouée", topic, evenement.eventId(), erreur);
            }
        });
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoi.run();
                }
            });
        } else {
            envoi.run();
        }
    }
}
