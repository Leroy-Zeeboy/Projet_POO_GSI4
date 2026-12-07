package fr.logecampus.bail.infrastructure.evenement;

import java.util.UUID;
import java.util.function.Consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.bail.application.ServiceBaux;
import fr.logecampus.bail.application.ServiceReservations;
import fr.logecampus.bail.infrastructure.persistance.EvenementsTraites;
import fr.logecampus.commun.evenement.Topics;

/**
 * Événements de paiement-service. Consommateurs idempotents (eventId). paiement.echoue n'est pas consommé :
 * un paiement en échec ne réserve rien (RG-09), la réservation reste en attente et peut être payée à nouveau.
 */
@Component
public class ConsommateurEvenements {

    private final ObjectMapper json;
    private final EvenementsTraites traites;
    private final ServiceReservations reservations;
    private final ServiceBaux baux;

    ConsommateurEvenements(ObjectMapper json, EvenementsTraites traites, ServiceReservations reservations,
            ServiceBaux baux) {
        this.json = json;
        this.traites = traites;
        this.reservations = reservations;
        this.baux = baux;
    }

    /** CAUTION seulement : confirme la réservation (EF-30) ou rattache la caution au bail signé (RG-08). */
    @KafkaListener(topics = Topics.PAIEMENT_CONFIRME)
    @Transactional
    public void paiementConfirme(String message) throws JsonProcessingException {
        traiter(message, p -> {
            if ("CAUTION".equals(p.path("type").asText())) {
                reservations.cautionPayee(uuid(p, "paiementId"), uuid(p, "logementId"), uuid(p, "etudiantId"),
                        uuid(p, "bailId"));
            }
        });
    }

    @KafkaListener(topics = Topics.LOYER_EN_RETARD)
    @Transactional
    public void loyerEnRetard(String message) throws JsonProcessingException {
        traiter(message, p -> baux.loyerEnRetard(uuid(p, "bailId")));
    }

    @KafkaListener(topics = Topics.LOYER_PAYE)
    @Transactional
    public void loyerPaye(String message) throws JsonProcessingException {
        traiter(message, p -> baux.loyerPaye(uuid(p, "bailId")));
    }

    private void traiter(String message, Consumer<JsonNode> action) throws JsonProcessingException {
        JsonNode evenement = json.readTree(message);
        if (traites.marquerSiNouveau(UUID.fromString(evenement.path("eventId").asText()),
                evenement.path("type").asText())) {
            action.accept(evenement.path("payload"));
        }
    }

    private static UUID uuid(JsonNode payload, String champ) {
        String valeur = payload.path(champ).asText("");
        return valeur.isBlank() ? null : UUID.fromString(valeur);
    }
}
