package fr.logecampus.utilisateur.infrastructure.evenement;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.utilisateur.application.ServiceEtudiants;
import fr.logecampus.utilisateur.infrastructure.persistance.EvenementsTraites;

/**
 * paiement.confirme de type INSCRIPTION : seul chemin vers le statut « Étudiant inscrit » (RG-01, RG-09).
 * Consommateur idempotent : un eventId déjà traité est ignoré.
 */
@Component
public class ConsommateurPaiements {

    private static final Logger LOG = LoggerFactory.getLogger(ConsommateurPaiements.class);

    private final ObjectMapper json;
    private final EvenementsTraites traites;
    private final ServiceEtudiants etudiants;

    ConsommateurPaiements(ObjectMapper json, EvenementsTraites traites, ServiceEtudiants etudiants) {
        this.json = json;
        this.traites = traites;
        this.etudiants = etudiants;
    }

    @KafkaListener(topics = Topics.PAIEMENT_CONFIRME)
    @Transactional
    public void paiementConfirme(String message) throws JsonProcessingException {
        JsonNode evenement = json.readTree(message);
        UUID eventId = UUID.fromString(evenement.path("eventId").asText());
        if (!traites.marquerSiNouveau(eventId, Topics.PAIEMENT_CONFIRME)) {
            LOG.debug("Événement {} déjà traité", eventId);
            return;
        }
        JsonNode payload = evenement.path("payload");
        if (!"INSCRIPTION".equals(payload.path("type").asText())) {
            return;
        }
        UUID etudiantId = UUID.fromString(payload.path("etudiantId").asText());
        etudiants.confirmerInscription(etudiantId, numeroRecu(payload));
    }

    /** Le numéro de quittance vient de paiement-service ; à défaut, il est dérivé du paiement (unique). */
    private static String numeroRecu(JsonNode payload) {
        for (String champ : new String[] {"recuNumero", "quittanceNumero"}) {
            String valeur = payload.path(champ).asText("");
            if (!valeur.isBlank()) {
                return valeur;
            }
        }
        return "INS-" + payload.path("paiementId").asText();
    }
}
