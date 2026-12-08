package fr.logecampus.logement.api;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.logement.application.ServiceAnnonces;
import fr.logecampus.logement.domaine.annonce.Annonce;

/** Lectures synchrones par paiement-service et bail-service (hors passerelle). Le client n'envoie jamais de montant. */
@RestController
class ControleurInterne {

    private final ServiceAnnonces service;

    ControleurInterne(ServiceAnnonces service) {
        this.service = service;
    }

    @GetMapping("/interne/logements/{logementId}/conditions")
    @PreAuthorize("isAuthenticated()")
    Dtos.ConditionsLogement conditions(@PathVariable UUID logementId) {
        Annonce a = service.trouver(logementId);
        return new Dtos.ConditionsLogement(a.id(), a.bailleurId(), a.caracteristiques().loyerMensuel().valeur(),
                a.caracteristiques().caution() == null ? null : a.caracteristiques().caution().valeur(), a.etat(),
                a.caracteristiques().titre(), a.caracteristiques().visiteDisponible());
    }
}
