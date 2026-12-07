package fr.logecampus.logement.api;

import java.time.Instant;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.logement.application.ServiceAvis;
import fr.logecampus.logement.domaine.avis.Avis;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Avis des locataires (EF-08, RG-17) et modération des avis signalés (A03, EF-58). L'auteur n'est jamais exposé. */
@RestController
@RequestMapping("/api/logements")
@Validated
class ControleurAvis {

    record DemandeAvis(@NotNull @Min(1) @Max(5) Integer note, @NotBlank @Size(max = 500) String commentaire) {
    }

    record DemandeSignalementAvis(@NotBlank @Size(max = 500) String motif) {
    }

    record DemandeModerationAvis(@NotNull ServiceAvis.Decision decision, @Size(max = 500) String motif) {
    }

    record AvisDto(UUID id, int note, String commentaire, String statut, Instant creeLe) {
    }

    record SyntheseAvis(List<AvisDto> avis, Double noteMoyenneLogement, int nombreAvisLogement,
            Double noteMoyenneBailleur, int nombreAvisBailleur) {
    }

    record AvisSignaleDto(UUID id, UUID logementId, String titreLogement, int note, String commentaire,
            String motifSignalement, Instant signaleLe) {
    }

    private final ServiceAvis service;

    ControleurAvis(ServiceAvis service) {
        this.service = service;
    }

    @GetMapping("/{logementId}/avis")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR', 'ADMIN')")
    SyntheseAvis lister(@PathVariable UUID logementId) {
        ServiceAvis.Synthese s = service.duLogement(logementId);
        return new SyntheseAvis(s.avis().stream().map(ControleurAvis::dto).toList(), s.noteMoyenneLogement(),
                s.nombreAvisLogement(), s.noteMoyenneBailleur(), s.nombreAvisBailleur());
    }

    @PostMapping("/{logementId}/avis")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    AvisDto deposer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID logementId,
            @Valid @RequestBody DemandeAvis demande) {
        return dto(service.deposer(UtilisateurConnecte.id(jwt), logementId, demande.note(), demande.commentaire()));
    }

    @PostMapping("/avis/{avisId}/signalement")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    void signaler(@PathVariable UUID avisId, @Valid @RequestBody DemandeSignalementAvis demande) {
        service.signaler(avisId, demande.motif());
    }

    @GetMapping("/avis/signales")
    @PreAuthorize("hasRole('ADMIN')")
    List<AvisSignaleDto> signales() {
        return service.signales().stream().map(s -> new AvisSignaleDto(s.avis().id(), s.avis().logementId(),
                s.titreLogement(), s.avis().note(), s.avis().commentaire(), s.avis().motifSignalement(),
                s.avis().signaleLe())).toList();
    }

    @PostMapping("/avis/{avisId}/moderation")
    @PreAuthorize("hasRole('ADMIN')")
    AvisDto moderer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID avisId,
            @Valid @RequestBody DemandeModerationAvis demande) {
        return dto(service.moderer(avisId, demande.decision(), demande.motif(), UtilisateurConnecte.id(jwt)));
    }

    private static AvisDto dto(Avis a) {
        return new AvisDto(a.id(), a.note(), a.commentaire(), a.etat().name(), a.creeLe());
    }
}
