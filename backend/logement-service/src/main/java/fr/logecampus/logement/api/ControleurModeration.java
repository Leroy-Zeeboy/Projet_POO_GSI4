package fr.logecampus.logement.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.logement.application.ServiceAnnonces;
import fr.logecampus.logement.application.ServiceModeration;
import fr.logecampus.logement.application.ServiceStatistiques;
import fr.logecampus.logement.domaine.moderation.Signalement;
import fr.logecampus.logement.domaine.moderation.StatutSignalement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Signalements (EF-32), modération des annonces (A03, EF-58), audit (EF-60) et indicateurs (EF-59). */
@RestController
@RequestMapping("/api/logements")
@Validated
class ControleurModeration {

    private final ServiceModeration moderation;
    private final ServiceAnnonces annonces;
    private final ServiceStatistiques statistiques;
    private final Mappeur mappeur;

    ControleurModeration(ServiceModeration moderation, ServiceAnnonces annonces, ServiceStatistiques statistiques,
            Mappeur mappeur) {
        this.moderation = moderation;
        this.annonces = annonces;
        this.statistiques = statistiques;
        this.mappeur = mappeur;
    }

    @PostMapping("/{logementId}/signalements")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    Dtos.SignalementDto signaler(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId,
            @Valid @RequestBody Dtos.DemandeSignalement demande) {
        return dto(moderation.signaler(UtilisateurConnecte.id(jwt), logementId, demande.motif()));
    }

    @GetMapping("/signalements")
    @PreAuthorize("hasRole('ADMIN')")
    List<Dtos.SignalementDto> signalements(@RequestParam(required = false) StatutSignalement statut) {
        return moderation.signalements(statut).stream().map(ControleurModeration::dto).toList();
    }

    /** A03 : vue regroupée par annonce attendue par l'écran web (signalements ouverts). */
    @GetMapping("/signalees")
    @PreAuthorize("hasRole('ADMIN')")
    List<ServiceModeration.AnnonceSignalee> signalees() {
        return moderation.annoncesSignalees();
    }

    @PostMapping("/signalements/{signalementId}/classement")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    void classer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID signalementId,
            @Valid @RequestBody Dtos.DemandeModeration demande) {
        moderation.classer(signalementId, demande.motif(), UtilisateurConnecte.id(jwt));
    }

    @PostMapping("/{logementId}/suspension")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.ResumeAnnonce suspendre(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId,
            @Valid @RequestBody Dtos.DemandeModeration demande) {
        return mappeur.resume(moderation.suspendre(logementId, demande.motif(), UtilisateurConnecte.id(jwt)),
                annonces.photos(logementId));
    }

    @PostMapping("/{logementId}/retablissement")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.ResumeAnnonce retablir(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId,
            @Valid @RequestBody Dtos.DemandeModeration demande) {
        return mappeur.resume(moderation.retablir(logementId, demande.motif(), UtilisateurConnecte.id(jwt)),
                annonces.photos(logementId));
    }

    @GetMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    List<Dtos.EntreeJournal> journal(@RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        return moderation.journal(page, taille).stream()
                .map(e -> new Dtos.EntreeJournal(e.id(), e.action(), e.acteurId(), e.cibleId(), e.motif(), e.survenuLe()))
                .toList();
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.Statistiques statistiques() {
        ServiceStatistiques.Statistiques s = statistiques.calculer();
        return new Dtos.Statistiques(s.annoncesParStatut(), s.tauxOccupationPourcent(), s.loyerMoyenMensuelParCampus());
    }

    private static Dtos.SignalementDto dto(Signalement s) {
        return new Dtos.SignalementDto(s.id(), s.logementId(), s.motif(), s.statut(), s.creeLe(), s.traiteLe());
    }
}
