package fr.logecampus.paiement.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.paiement.application.ServiceRappels;

/**
 * Rappels des opérateurs : aucune session utilisateur, la signature X-Momo-Signature fait foi (RG-09).
 * Chemin public déclaré dans logecampus.securite.chemins-publics ; le corps brut est vérifié avant toute lecture.
 */
@RestController
public class RappelOperateurController {

    private final ServiceRappels service;

    public RappelOperateurController(ServiceRappels service) {
        this.service = service;
    }

    @PostMapping("/api/paiements/callback/{operateur}")
    public ResponseEntity<Void> recevoir(@PathVariable String operateur,
            @RequestHeader(value = "X-Momo-Signature", required = false) String signature,
            @RequestBody String corps) {
        service.traiter(operateur, corps, signature);
        return ResponseEntity.ok().build();
    }
}
