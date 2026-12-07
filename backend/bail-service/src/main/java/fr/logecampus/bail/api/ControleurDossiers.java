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

import fr.logecampus.bail.application.ServiceDossiers;
import fr.logecampus.bail.domaine.dossier.EtatDossier;
import jakarta.validation.Valid;

/** E08, E09, B05 : dossiers de location (EF-28, EF-29). */
@RestController
@RequestMapping("/api/dossiers")
class ControleurDossiers {

    private final ServiceDossiers dossiers;

    ControleurDossiers(ServiceDossiers dossiers) {
        this.dossiers = dossiers;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    Dtos.Dossier deposer(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dtos.DemandeDossier demande) {
        return Mappeur.dossier(dossiers.deposer(UtilisateurConnecte.id(jwt), UtilisateurConnecte.nom(jwt),
                demande.logementId(), demande.contactEtudiant(), demande.dateEntreeSouhaitee(), demande.message()));
    }

    @GetMapping("/miens")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    List<Dtos.Dossier> miens(@AuthenticationPrincipal Jwt jwt) {
        return dossiers.mesDossiers(UtilisateurConnecte.id(jwt)).stream().map(Mappeur::dossier).toList();
    }

    @GetMapping("/recus")
    @PreAuthorize("hasRole('BAILLEUR')")
    List<Dtos.DossierRecu> recus(@AuthenticationPrincipal Jwt jwt, @RequestParam(required = false) EtatDossier statut) {
        return dossiers.recus(UtilisateurConnecte.id(jwt), statut).stream().map(Mappeur::dossierRecu).toList();
    }

    @PostMapping("/{dossierId}/decision")
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.Dossier decider(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID dossierId,
            @Valid @RequestBody Dtos.DemandeDecisionDossier demande) {
        return Mappeur.dossier(dossiers.decider(dossierId, UtilisateurConnecte.id(jwt), demande.decision(),
                demande.motif()));
    }
}
