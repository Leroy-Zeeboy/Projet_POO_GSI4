package fr.logecampus.maintenance.infrastructure.bail;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Contrat bail-service `GET /interne/baux/actif` (openapi.yaml de bail-service, RG-13). */
@FeignClient(name = "bail-service", url = "${logecampus.bail-service.url:}",
        configuration = ConfigurationJetonService.class)
interface BailServiceClient {

    @GetMapping("/interne/baux/actif")
    BailActifReponse lireBailActif(@RequestParam("etudiantId") String etudiantId);

    record BailActifReponse(String bailId, String logementId, String bailleurId) {
    }
}
