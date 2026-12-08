package fr.logecampus.bail.infrastructure.externe;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** logement-service, contrat /interne/logements/{logementId}/conditions. */
@FeignClient(name = "logement-service", url = "${logecampus.services.logement:}")
interface ClientLogement {

    @GetMapping("/interne/logements/{logementId}/conditions")
    Conditions conditions(@PathVariable UUID logementId);

    record Conditions(UUID logementId, UUID bailleurId, long loyerMensuelFcfa, Long cautionFcfa, String statut,
            String titre, Boolean visiteDisponible) {
    }
}
