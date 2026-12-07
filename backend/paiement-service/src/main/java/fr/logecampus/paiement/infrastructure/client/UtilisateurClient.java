package fr.logecampus.paiement.infrastructure.client;

import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * utilisateur-service. Le numéro de retrait ne transite que de service à service (RG-10)
 * et n'est jamais renvoyé par l'API publique de paiement-service (RG-02).
 */
@FeignClient(name = "utilisateur-service", url = "${logecampus.services.utilisateur:}")
public interface UtilisateurClient {

    @GetMapping("/interne/bailleurs/{bailleurId}/coordonnees-retrait")
    CoordonneesRetraitDto coordonneesRetrait(@PathVariable UUID bailleurId);

    record CoordonneesRetraitDto(UUID bailleurId, String statut, String operateurRetrait, String numeroRetrait) {

        @Override
        public String toString() {
            return "CoordonneesRetraitDto[" + bailleurId + ", " + statut + ", " + operateurRetrait + "]";
        }
    }
}
