package fr.logecampus.recherche.infrastructure;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.recherche.application.ServiceIndexation;

/** Abonnements Kafka : annonce.* et bailleur.suspendu (documentation/evenements.md). */
@Component
public class ConsommateurAnnonces {

    private final ObjectMapper json;
    private final ServiceIndexation indexation;

    public ConsommateurAnnonces(ObjectMapper json, ServiceIndexation indexation) {
        this.json = json;
        this.indexation = indexation;
    }

    @KafkaListener(topics = {Topics.ANNONCE_PUBLIEE, Topics.ANNONCE_MODIFIEE, Topics.ANNONCE_STATUT_CHANGE,
            Topics.BAILLEUR_SUSPENDU})
    public void recevoir(String message) throws JsonProcessingException {
        indexation.recevoir(json.readTree(message));
    }
}
