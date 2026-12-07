package fr.logecampus.paiement.infrastructure.client;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** logement-service : GET /interne/logements/{id}/conditions (contrat de logement-service). */
@FeignClient(name = "logement-service", url = "${logecampus.services.logement:}")
public interface LogementClient {

    @GetMapping("/interne/logements/{logementId}/conditions")
    ConditionsDto conditions(@PathVariable UUID logementId);

    record ConditionsDto(UUID logementId, UUID bailleurId, Long loyerMensuelFcfa, Long cautionFcfa, String statut) {
    }
}
