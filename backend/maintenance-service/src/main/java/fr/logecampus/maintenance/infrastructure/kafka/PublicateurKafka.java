package fr.logecampus.maintenance.infrastructure.kafka;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Evenement;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.PublicateurEvenements;

/**
 * Publie panne.signalee et incident.statut-change (schémas v1 de backend/commun).
 * Clé Kafka : identifiant de l'incident, pour garder l'ordre des changements.
 * Les champs requis du schéma sont complétés par des champs facultatifs (bailleurId, etudiantId,
 * logementId) qui permettent à notification-service de trouver le destinataire (EF-47).
 */
@Component
class PublicateurKafka implements PublicateurEvenements {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    PublicateurKafka(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @Override
    public void panneSignalee(Incident incident) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("incidentId", incident.id());
        payload.put("bailId", incident.bailId());
        payload.put("type", incident.type().name());
        payload.put("logementId", incident.logementId());
        payload.put("bailleurId", incident.bailleurId());
        payload.put("etudiantId", incident.locataireId());
        publier(Topics.PANNE_SIGNALEE, incident.id(), payload);
    }

    @Override
    public void statutChange(Incident incident) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("incidentId", incident.id());
        payload.put("statut", incident.statut().name());
        payload.put("bailId", incident.bailId());
        payload.put("bailleurId", incident.bailleurId());
        payload.put("etudiantId", incident.locataireId());
        publier(Topics.INCIDENT_STATUT_CHANGE, incident.id(), payload);
    }

    private void publier(String topic, String cle, Map<String, Object> payload) {
        try {
            kafka.send(topic, cle, json.writeValueAsString(Evenement.nouveau(topic, 1, payload)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Sérialisation de l'événement " + topic + " impossible", e);
        }
    }
}
