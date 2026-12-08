package fr.logecampus.utilisateur.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.utilisateur.application.ServiceEtudiants;
import jakarta.validation.Valid;

/** Profil étudiant et statut d'inscription (en-tête, E16). Aucun endpoint n'accorde le statut INSCRIT (RG-09). */
@RestController
@RequestMapping("/api/comptes/etudiants/moi")
class ControleurEtudiants {

    private final ServiceEtudiants service;

    ControleurEtudiants(ServiceEtudiants service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT')")
    Dtos.ProfilEtudiant lire(@AuthenticationPrincipal Jwt jwt) {
        return Mappeur.profil(service.profil(UtilisateurConnecte.id(jwt), UtilisateurConnecte.nom(jwt)));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT')")
    Dtos.ProfilEtudiant modifier(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody Dtos.ModificationProfilEtudiant demande) {
        return Mappeur.profil(service.modifier(UtilisateurConnecte.id(jwt), UtilisateurConnecte.nom(jwt),
                demande.nomComplet(), demande.campus(), demande.typeLogementPrefere(), demande.budgetMaxFcfa()));
    }
}
