package fr.logecampus.bail.api;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.bail.application.ServiceBaux;
import fr.logecampus.bail.application.ServiceVisites;
import fr.logecampus.bail.domaine.commun.RessourceIntrouvableException;

/** Contrôles synchrones des autres services, non routés par la passerelle. */
@RestController
@RequestMapping("/interne")
class ControleurInterne {

    private final ServiceBaux baux;
    private final ServiceVisites visites;

    ControleurInterne(ServiceBaux baux, ServiceVisites visites) {
        this.baux = baux;
        this.visites = visites;
    }

    /** RG-13 : maintenance-service vérifie le bail actif avant un signalement. */
    @GetMapping("/baux/actif")
    @PreAuthorize("isAuthenticated()")
    Dtos.BailActif bailActif(@RequestParam UUID etudiantId) {
        return baux.bailEnCours(etudiantId).map(b -> new Dtos.BailActif(b.id(), b.logementId(), b.bailleurId()))
                .orElseThrow(() -> new RessourceIntrouvableException("Aucun bail actif."));
    }

    /** EF-32 : logement-service vérifie qu'une visite a eu lieu avant un signalement d'annonce. */
    @GetMapping("/visites/effectuee")
    @PreAuthorize("isAuthenticated()")
    Dtos.VisiteEffectuee visiteEffectuee(@RequestParam UUID etudiantId, @RequestParam UUID logementId) {
        return new Dtos.VisiteEffectuee(visites.aVisite(etudiantId, logementId));
    }
}
