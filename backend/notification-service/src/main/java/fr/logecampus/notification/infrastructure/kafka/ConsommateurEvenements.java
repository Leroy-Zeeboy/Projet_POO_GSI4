package fr.logecampus.notification.infrastructure.kafka;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.notification.application.TraitementEvenements;

/**
 * Abonnement aux événements métier de documentation/evenements.md (consommateur « notification »).
 * Lit l'enveloppe commune ; un message illisible est journalisé puis ignoré pour ne pas bloquer la partition.
 */
@Component
class ConsommateurEvenements {

    private static final Logger LOG = LoggerFactory.getLogger(ConsommateurEvenements.class);
    private static final TypeReference<Map<String, Object>> CARTE = new TypeReference<>() { };

    private final TraitementEvenements traitement;
    private final ObjectMapper json;

    ConsommateurEvenements(TraitementEvenements traitement, ObjectMapper json) {
        this.traitement = traitement;
        this.json = json;
    }

    @KafkaListener(topics = {
            Topics.BAILLEUR_VALIDE, Topics.BAILLEUR_SUSPENDU, Topics.ETUDIANT_INSCRIT,
            Topics.PAIEMENT_CONFIRME, Topics.PAIEMENT_ECHOUE, Topics.VISITE_DEMANDEE, Topics.VISITE_DECIDEE,
            Topics.DOSSIER_DEPOSE, Topics.DOSSIER_DECIDE, Topics.CHAMBRE_RESERVEE, Topics.BAIL_SIGNE,
            Topics.LOYER_PAYE, Topics.RETRAIT_EFFECTUE, Topics.PANNE_SIGNALEE, Topics.INCIDENT_STATUT_CHANGE,
            Topics.CANDIDATURE_ATTRIBUEE, Topics.BAILLEUR_A_CORRIGER, Topics.RESERVATION_ANNULEE,
            Topics.PAIEMENT_REMBOURSE, Topics.LOYER_RELANCE, Topics.LOYER_EN_RETARD, Topics.CAUTION_RESTITUEE,
            Topics.CITE_CAUTION_RESTITUEE, Topics.ANNONCE_PUBLIEE})
    void recevoir(String message) {
        recevoirMessage(message);
    }

    /** Séparé de l'annotation pour être testé sans Kafka. */
    void recevoirMessage(String message) {
        Map<String, Object> enveloppe;
        try {
            enveloppe = json.readValue(message, CARTE);
        } catch (JsonProcessingException e) {
            LOG.warn("Message Kafka illisible ignoré : {}", e.getOriginalMessage());
            return;
        }
        Object eventId = enveloppe.get("eventId");
        Object type = enveloppe.get("type");
        if (eventId == null || type == null || !(enveloppe.get("payload") instanceof Map<?, ?> payload)) {
            LOG.warn("Enveloppe d'événement incomplète ignorée (eventId={}, type={})", eventId, type);
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> donnees = (Map<String, Object>) payload;
        traitement.traiter(String.valueOf(eventId), String.valueOf(type), donnees);
    }
}
