package fr.logecampus.paiement.api;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.api.Dtos.DemandeRetraitDto;
import fr.logecampus.paiement.api.Dtos.PageDto;
import fr.logecampus.paiement.api.Dtos.RetraitDto;
import fr.logecampus.paiement.application.Resultat;
import fr.logecampus.paiement.application.ServiceRetraits;
import fr.logecampus.paiement.domaine.Decaissement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Retraits du bailleur vers son seul numéro enregistré : la demande ne contient aucun numéro (RG-10). */
@RestController
@Validated
@RequestMapping("/api/retraits")
@PreAuthorize("hasRole('BAILLEUR')")
public class RetraitController {

    private final ServiceRetraits service;

    public RetraitController(ServiceRetraits service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RetraitDto> demander(@AuthenticationPrincipal Jwt jwt,
            @RequestHeader("Idempotency-Key") UUID cle, @Valid @RequestBody DemandeRetraitDto d) {
        Resultat<Decaissement> r = service.demander(Convertisseur.utilisateur(jwt), MontantFcfa.de(d.montantFcfa()), cle);
        RetraitDto dto = Convertisseur.retrait(r.valeur());
        if (!r.nouveau()) {
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.accepted().location(URI.create("/api/retraits/" + dto.id())).body(dto);
    }

    @GetMapping
    public PageDto<RetraitDto> lister(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        return Convertisseur.page(service.lister(Convertisseur.utilisateur(jwt), page, taille), Convertisseur::retrait);
    }

    @GetMapping("/{retraitId}")
    public RetraitDto lire(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID retraitId) {
        return Convertisseur.retrait(service.lire(Convertisseur.utilisateur(jwt), retraitId));
    }
}
