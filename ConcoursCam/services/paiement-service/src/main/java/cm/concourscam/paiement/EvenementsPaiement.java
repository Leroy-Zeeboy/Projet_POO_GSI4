package cm.concourscam.paiement;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ce que paiement-service échange avec Kafka. Les formats sont dans contracts/events/ :
 * candidature.soumise (écouté) et paiement.confirme (publié).
 */
@Component
public class EvenementsPaiement {

    private static final Logger log = LoggerFactory.getLogger(EvenementsPaiement.class);

    static final String SUJET_CANDIDATURE_SOUMISE = "candidature.soumise";
    static final String SUJET_PAIEMENT_CONFIRME = "paiement.confirme";

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;
    private final CandidatureConnueRepository candidatures;
    private final EvenementTraiteRepository evenementsTraites;

    public EvenementsPaiement(KafkaTemplate<String, String> kafka, ObjectMapper json,
                              CandidatureConnueRepository candidatures,
                              EvenementTraiteRepository evenementsTraites) {
        this.kafka = kafka;
        this.json = json;
        this.candidatures = candidatures;
        this.evenementsTraites = evenementsTraites;
    }

    // ---- écouter candidature.soumise ----
    @KafkaListener(topics = SUJET_CANDIDATURE_SOUMISE)
    @Transactional
    public void surCandidatureSoumise(String message) {
        UUID eventId;
        CandidatureConnue candidature;
        try {
            JsonNode racine = json.readTree(message);
            if (!SUJET_CANDIDATURE_SOUMISE.equals(racine.path("type").asText(""))) {
                log.warn("Événement ignoré : type inattendu.");
                return;
            }
            eventId = UUID.fromString(racine.path("eventId").asText(""));
            JsonNode d = racine.path("data");
            String numero = d.path("numero").asText("");
            JsonNode frais = d.path("fraisInscription");
            if (numero.isBlank() || !frais.isIntegralNumber() || frais.asLong() < 0) {
                log.warn("Événement {} ignoré : données invalides.", eventId);
                return;
            }
            candidature = new CandidatureConnue(
                    UUID.fromString(d.path("candidatureId").asText("")),
                    numero,
                    UUID.fromString(d.path("candidatId").asText("")),
                    UUID.fromString(d.path("concoursId").asText("")),
                    UUID.fromString(d.path("etablissementId").asText("")),
                    frais.asLong());
        } catch (JsonProcessingException | IllegalArgumentException e) {
            // Message illisible : on l'ignore (le relire ne le réparerait pas).
            log.warn("Événement candidature.soumise ignoré : message invalide.");
            return;
        }

        // Kafka peut livrer deux fois le même message : on ignore un eventId déjà traité
        if (evenementsTraites.existsById(eventId)) {
            log.info("Événement {} déjà traité, ignoré.", eventId);
            return;
        }
        candidatures.save(candidature);
        evenementsTraites.save(new EvenementTraite(eventId, OffsetDateTime.now()));
    }

    // ---- publier paiement.confirme (clé = candidatureId, sans téléphone) ----
    public void publierPaiementConfirme(Paiement paiement) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("candidatureId", paiement.getCandidatureId().toString());
        data.put("paiementId", paiement.getId().toString());
        data.put("montant", paiement.getMontant());
        data.put("operateur", paiement.getOperateur().name());

        Map<String, Object> enveloppe = new LinkedHashMap<>();
        enveloppe.put("eventId", UUID.randomUUID().toString());
        enveloppe.put("type", SUJET_PAIEMENT_CONFIRME);
        enveloppe.put("version", 1);
        enveloppe.put("occurredAt", OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        enveloppe.put("data", data);

        try {
            String message = json.writeValueAsString(enveloppe);
            // On attend la réponse de Kafka : si la publication échoue, la transaction est annulée,
            // le paiement reste EN_ATTENTE et la confirmation sera rejouée (pas d'événement perdu).
            kafka.send(SUJET_PAIEMENT_CONFIRME, paiement.getCandidatureId().toString(), message)
                    .get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ApiException.indisponible("EVENEMENT_INDISPONIBLE", "La publication de l'événement a été interrompue.");
        } catch (JsonProcessingException | ExecutionException | TimeoutException e) {
            log.error("Publication de paiement.confirme impossible", e);
            throw ApiException.indisponible("EVENEMENT_INDISPONIBLE", "Le bus d'événements ne répond pas. Réessayez plus tard.");
        }
    }
}
