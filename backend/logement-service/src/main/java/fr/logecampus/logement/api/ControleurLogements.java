package fr.logecampus.logement.api;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.securite.Roles;
import fr.logecampus.logement.application.Fichier;
import fr.logecampus.logement.application.ServiceAnnonces;
import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import jakarta.validation.Valid;

/** Publication et gestion des annonces (B03, B04) ; fiche détaillée réservée aux inscrits (E03, EF-21). */
@RestController
@RequestMapping("/api/logements")
class ControleurLogements {

    private final ServiceAnnonces service;
    private final Mappeur mappeur;

    ControleurLogements(ServiceAnnonces service, Mappeur mappeur) {
        this.service = service;
        this.mappeur = mappeur;
    }

    @PostMapping
    @PreAuthorize("hasRole('BAILLEUR')")
    ResponseEntity<Dtos.LogementDetail> publier(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody Dtos.DemandeLogement demande) {
        Annonce annonce = service.publier(UtilisateurConnecte.id(jwt), Mappeur.caracteristiques(demande));
        return ResponseEntity.created(URI.create("/api/logements/" + annonce.id()))
                .body(mappeur.detail(annonce, List.of()));
    }

    @GetMapping("/miens")
    @PreAuthorize("hasRole('BAILLEUR')")
    List<Dtos.ResumeAnnonce> mesAnnonces(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) EtatAnnonce statut) {
        return service.mesAnnonces(UtilisateurConnecte.id(jwt), statut).stream()
                .map(a -> mappeur.resume(a, service.photos(a.id()))).toList();
    }

    @GetMapping("/{logementId}")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    Dtos.LogementDetail lire(@AuthenticationPrincipal Jwt jwt, Authentication authentification,
            @PathVariable UUID logementId) {
        Annonce annonce = service.lire(logementId, UtilisateurConnecte.id(jwt),
                UtilisateurConnecte.aLeRole(authentification, Roles.ETUDIANT_INSCRIT));
        return mappeur.detail(annonce, service.photos(logementId));
    }

    @PutMapping("/{logementId}")
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.LogementDetail modifier(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId,
            @Valid @RequestBody Dtos.DemandeLogement demande) {
        Annonce annonce = service.modifier(logementId, UtilisateurConnecte.id(jwt), Mappeur.caracteristiques(demande));
        return mappeur.detail(annonce, service.photos(logementId));
    }

    @PostMapping("/{logementId}/duplication")
    @PreAuthorize("hasRole('BAILLEUR')")
    ResponseEntity<Dtos.LogementDetail> dupliquer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId) {
        Annonce copie = service.dupliquer(logementId, UtilisateurConnecte.id(jwt));
        return ResponseEntity.created(URI.create("/api/logements/" + copie.id())).body(mappeur.detail(copie, List.of()));
    }

    @PostMapping("/loyers")
    @PreAuthorize("hasRole('BAILLEUR')")
    List<Dtos.ResumeAnnonce> modifierLoyers(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody Dtos.DemandeLoyersEnLot demande) {
        java.util.Map<UUID, MontantFcfa> loyers = new java.util.LinkedHashMap<>();
        demande.loyers().forEach(l -> loyers.put(l.logementId(), MontantFcfa.de(l.loyerMensuelFcfa())));
        return service.modifierLoyers(UtilisateurConnecte.id(jwt), loyers).stream()
                .map(a -> mappeur.resume(a, service.photos(a.id()))).toList();
    }

    @PostMapping("/{logementId}/archivage")
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.ResumeAnnonce archiver(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId) {
        Annonce annonce = service.archiver(logementId, UtilisateurConnecte.id(jwt));
        return mappeur.resume(annonce, service.photos(logementId));
    }

    @PostMapping(path = "/{logementId}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.PhotoDto ajouterPhoto(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId,
            @RequestParam("fichier") MultipartFile fichier) throws IOException {
        return mappeur.photo(service.ajouterPhoto(logementId, UtilisateurConnecte.id(jwt),
                new Fichier(fichier.getOriginalFilename(), fichier.getBytes())));
    }

    @DeleteMapping("/{logementId}/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('BAILLEUR')")
    void supprimerPhoto(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId, @PathVariable UUID photoId) {
        service.supprimerPhoto(logementId, photoId, UtilisateurConnecte.id(jwt));
    }
}
