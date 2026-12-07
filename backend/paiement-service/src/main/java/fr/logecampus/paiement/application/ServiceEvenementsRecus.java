package fr.logecampus.paiement.application;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository.BailSuivi;
import fr.logecampus.paiement.infrastructure.persistance.EvenementTraiteRepository;

/** Événements consommés par paiement-service, idempotents par eventId (table evenement_traite). */
@Service
public class ServiceEvenementsRecus {

    private final EvenementTraiteRepository traites;
    private final ServiceEcheancier echeancier;
    private final ServiceCaution caution;

    public ServiceEvenementsRecus(EvenementTraiteRepository traites, ServiceEcheancier echeancier,
            ServiceCaution caution) {
        this.traites = traites;
        this.echeancier = echeancier;
        this.caution = caution;
    }

    /** Le marquage et l'effet sont dans la même transaction : un échec laisse l'événement à retraiter. */
    @Transactional
    public void recevoir(JsonNode enveloppe) {
        UUID eventId = UUID.fromString(enveloppe.path("eventId").asText());
        String type = enveloppe.path("type").asText();
        if (!traites.marquer(eventId, type)) {
            return;
        }
        JsonNode p = enveloppe.path("payload");
        switch (type) {
            case Topics.BAIL_SIGNE -> echeancier.surBailSigne(new BailSuivi(uuid(p, "bailId"), uuid(p, "logementId"),
                    uuid(p, "etudiantId"), uuid(p, "bailleurId"), montant(p, "loyerMensuelFcfa"),
                    montant(p, "cautionFcfa"), montant(p, "penaliteRetardFcfa"),
                    LocalDate.parse(p.path("dateDebut").asText()), p.path("dureeMois").asInt(), false));
            case Topics.BAIL_TERMINE -> caution.surBailTermine(uuid(p, "bailId"), montant(p, "degradationsFcfa"),
                    LocalDate.parse(p.path("dateSortie").asText()));
            case Topics.RESERVATION_ANNULEE -> caution.surReservationAnnulee(uuid(p, "logementId"),
                    uuid(p, "etudiantId"), p.path("motif").asText(), p.hasNonNull("paiementId") ? uuid(p, "paiementId") : null);
            default -> throw new IllegalArgumentException("Événement inattendu : " + type);
        }
    }

    private static UUID uuid(JsonNode p, String champ) {
        return UUID.fromString(p.path(champ).asText());
    }

    private static MontantFcfa montant(JsonNode p, String champ) {
        return MontantFcfa.de(p.path(champ).asLong(0));
    }
}
