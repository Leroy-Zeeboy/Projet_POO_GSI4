package fr.logecampus.cite.infrastructure.kafka;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.cite.application.CandidatureAttribuee;
import fr.logecampus.commun.evenement.Evenement;
import fr.logecampus.commun.evenement.Topics;

/**
 * Publie candidature.attribuee (schéma candidature.attribuee.v1.json) une fois la transaction validée,
 * pour ne jamais annoncer une attribution annulée. Clé Kafka : identifiant de la candidature.
 */
@Component
class PublicationCandidatureAttribuee {

    private static final Logger LOG = LoggerFactory.getLogger(PublicationCandidatureAttribuee.class);
    /** La date limite affichée à l'étudiant est celle du Cameroun (AGENTS.md, dates). */
    private static final ZoneId DOUALA = ZoneId.of("Africa/Douala");

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    PublicationCandidatureAttribuee(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @TransactionalEventListener
    void publier(CandidatureAttribuee fait) throws JsonProcessingException {
        Map<String, Object> payload = Map.of(
                "candidatureId", fait.candidatureId().toString(),
                "etudiantId", fait.etudiantId(),
                "chambre", fait.chambre(),
                "dateLimiteAcceptation", LocalDate.ofInstant(fait.dateLimiteAcceptation(), DOUALA).toString());
        Evenement<Map<String, Object>> evenement = Evenement.nouveau(Topics.CANDIDATURE_ATTRIBUEE, 1, payload);
        kafka.send(Topics.CANDIDATURE_ATTRIBUEE, fait.candidatureId().toString(), json.writeValueAsString(evenement));
        LOG.info("candidature.attribuee publié pour la candidature {}", fait.candidatureId());
    }
}
