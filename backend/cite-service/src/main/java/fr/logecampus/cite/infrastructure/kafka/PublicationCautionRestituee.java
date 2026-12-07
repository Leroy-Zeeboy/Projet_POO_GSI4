package fr.logecampus.cite.infrastructure.kafka;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.cite.application.CautionCiteRestituee;
import fr.logecampus.commun.evenement.Evenement;
import fr.logecampus.commun.evenement.Topics;

/**
 * Publie cite.caution-restituee (schéma cite.caution-restituee.v1.json) une fois la transaction validée,
 * pour n'annoncer qu'une sortie réellement signée. Clé Kafka : identifiant de la candidature.
 */
@Component
class PublicationCautionRestituee {

    private static final Logger LOG = LoggerFactory.getLogger(PublicationCautionRestituee.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    PublicationCautionRestituee(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @TransactionalEventListener
    void publier(CautionCiteRestituee fait) throws JsonProcessingException {
        Map<String, Object> payload = new HashMap<>();
        payload.put("etudiantId", fait.etudiantId());
        payload.put("montantRestitueFcfa", fait.restituee().valeur());
        payload.put("etatDesLieuxId", fait.etatDesLieuxId().toString());
        payload.put("candidatureId", fait.candidatureId().toString());
        payload.put("cautionFcfa", fait.caution().valeur());
        payload.put("retenuesFcfa", fait.caution().valeur() - fait.restituee().valeur());
        if (fait.chambre() != null) {
            payload.put("chambre", fait.chambre());
        }
        Evenement<Map<String, Object>> evenement = Evenement.nouveau(Topics.CITE_CAUTION_RESTITUEE, 1, payload);
        kafka.send(Topics.CITE_CAUTION_RESTITUEE, fait.candidatureId().toString(), json.writeValueAsString(evenement));
        LOG.info("cite.caution-restituee publié pour la candidature {}", fait.candidatureId());
    }
}
