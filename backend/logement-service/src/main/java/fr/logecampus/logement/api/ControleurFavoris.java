package fr.logecampus.logement.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.logement.application.ServiceAnnonces;
import fr.logecampus.logement.application.ServiceFavoris;

/** Favoris de l'étudiant inscrit (E15, EF-20). */
@RestController
@RequestMapping("/api/favoris")
class ControleurFavoris {

    private final ServiceFavoris service;
    private final ServiceAnnonces annonces;
    private final Mappeur mappeur;

    ControleurFavoris(ServiceFavoris service, ServiceAnnonces annonces, Mappeur mappeur) {
        this.service = service;
        this.annonces = annonces;
        this.mappeur = mappeur;
    }

    @GetMapping
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    List<Dtos.ResumeAnnonce> lister(@AuthenticationPrincipal Jwt jwt) {
        return service.lister(UtilisateurConnecte.id(jwt)).stream()
                .map(a -> mappeur.resume(a, annonces.photos(a.id()))).toList();
    }

    @PutMapping("/{logementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    void ajouter(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId) {
        service.ajouter(UtilisateurConnecte.id(jwt), logementId);
    }

    @DeleteMapping("/{logementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    void retirer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId) {
        service.retirer(UtilisateurConnecte.id(jwt), logementId);
    }
}
