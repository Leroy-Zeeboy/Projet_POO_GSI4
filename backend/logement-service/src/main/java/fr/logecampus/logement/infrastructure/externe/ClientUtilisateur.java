package fr.logecampus.logement.infrastructure.externe;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** utilisateur-service, contrat /interne/bailleurs/{bailleurId}/validation. */
@FeignClient(name = "utilisateur-service", url = "${logecampus.services.utilisateur:}")
interface ClientUtilisateur {

    @GetMapping("/interne/bailleurs/{bailleurId}/validation")
    Validation validation(@PathVariable UUID bailleurId);

    record Validation(UUID bailleurId, String statut, boolean peutPublier) {
    }
}
