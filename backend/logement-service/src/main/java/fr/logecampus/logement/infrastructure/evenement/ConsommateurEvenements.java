package fr.logecampus.logement.infrastructure.evenement;

import java.util.UUID;
import java.util.function.Consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.logement.application.ServiceModeration;
import fr.logecampus.logement.application.ServiceOccupation;
import fr.logecampus.logement.infrastructure.persistance.EvenementsTraites;

/** Consommateurs idempotents : un eventId déjà traité est ignoré (evenements.md). */
@Component
public class ConsommateurEvenements {

    private final ObjectMapper json;
    private final EvenementsTraites traites;
    private final ServiceOccupation occupation;
    private final ServiceModeration moderation;

    ConsommateurEvenements(ObjectMapper json, EvenementsTraites traites, ServiceOccupation occupation,
            ServiceModeration moderation) {
        this.json = json;
        this.traites = traites;
        this.occupation = occupation;
        this.moderation = moderation;
    }

    @KafkaListener(topics = Topics.CHAMBRE_RESERVEE)
    @Transactional
    public void chambreReservee(String message) throws JsonProcessingException {
        traiter(message, p -> occupation.reserver(uuid(p, "logementId")));
    }

    @KafkaListener(topics = Topics.BAIL_SIGNE)
    @Transactional
    public void bailSigne(String message) throws JsonProcessingException {
        traiter(message, p -> occupation.louer(uuid(p, "bailId"), uuid(p, "logementId"),
                uuidFacultatif(p, "etudiantId"), uuidFacultatif(p, "bailleurId")));
    }

    @KafkaListener(topics = Topics.BAIL_TERMINE)
    @Transactional
    public void bailTermine(String message) throws JsonProcessingException {
        traiter(message, p -> occupation.terminerBail(uuid(p, "bailId")));
    }

    @KafkaListener(topics = Topics.RESERVATION_ANNULEE)
    @Transactional
    public void reservationAnnulee(String message) throws JsonProcessingException {
        traiter(message, p -> occupation.annulerReservation(uuid(p, "logementId")));
    }

    /** RG-16 : annonces du bailleur suspendu retirées du catalogue. */
    @KafkaListener(topics = Topics.BAILLEUR_SUSPENDU)
    @Transactional
    public void bailleurSuspendu(String message) throws JsonProcessingException {
        traiter(message, p -> moderation.suspendreAnnoncesDuBailleur(uuid(p, "bailleurId")));
    }

    private void traiter(String message, Consumer<JsonNode> action) throws JsonProcessingException {
        JsonNode evenement = json.readTree(message);
        if (traites.marquerSiNouveau(UUID.fromString(evenement.path("eventId").asText()),
                evenement.path("type").asText())) {
            action.accept(evenement.path("payload"));
        }
    }

    /** Champ absent : null (un bail sans locataire connu n'ouvre simplement pas le droit d'avis, RG-17). */
    private static UUID uuidFacultatif(JsonNode payload, String champ) {
        JsonNode valeur = payload.path(champ);
        return valeur.isTextual() ? UUID.fromString(valeur.asText()) : null;
    }

    private static UUID uuid(JsonNode payload, String champ) {
        return UUID.fromString(payload.path(champ).asText());
    }
}
