package fr.logecampus.bail.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.bail.application.ServiceVisites;
import fr.logecampus.bail.domaine.visite.EtatVisite;
import jakarta.validation.Valid;

/** E06, E07, B06 : visites gratuites (EF-25, EF-26, RG-04). */
@RestController
@RequestMapping("/api/visites")
class ControleurVisites {

    private final ServiceVisites visites;

    ControleurVisites(ServiceVisites visites) {
        this.visites = visites;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    Dtos.Visite demander(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dtos.DemandeVisite demande) {
        return Mappeur.visite(visites.demander(UtilisateurConnecte.id(jwt), demande.logementId(), demande.date(),
                demande.creneau()));
    }

    @GetMapping("/miennes")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    List<Dtos.Visite> miennes(@AuthenticationPrincipal Jwt jwt) {
        return visites.mesVisites(UtilisateurConnecte.id(jwt)).stream().map(Mappeur::visite).toList();
    }

    @GetMapping("/recues")
    @PreAuthorize("hasRole('BAILLEUR')")
    List<Dtos.Visite> recues(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) EtatVisite statut) {
        return visites.recues(UtilisateurConnecte.id(jwt), statut).stream().map(Mappeur::visite).toList();
    }

    @PostMapping("/{visiteId}/decision")
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.Visite decider(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID visiteId,
            @Valid @RequestBody Dtos.DemandeDecisionVisite demande) {
        return Mappeur.visite(visites.decider(visiteId, UtilisateurConnecte.id(jwt), demande.decision(),
                demande.nouvelleDate(), demande.nouveauCreneau()));
    }
}
