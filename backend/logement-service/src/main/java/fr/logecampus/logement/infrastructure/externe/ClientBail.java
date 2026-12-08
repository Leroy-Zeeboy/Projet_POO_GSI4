package fr.logecampus.logement.infrastructure.externe;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** bail-service, contrat /interne/visites/effectuee. */
@FeignClient(name = "bail-service", url = "${logecampus.services.bail:}")
interface ClientBail {

    @GetMapping("/interne/visites/effectuee")
    VisiteEffectuee visiteEffectuee(@RequestParam UUID etudiantId, @RequestParam UUID logementId);

    record VisiteEffectuee(boolean effectuee) {
    }
}
