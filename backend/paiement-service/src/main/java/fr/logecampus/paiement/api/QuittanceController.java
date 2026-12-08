package fr.logecampus.paiement.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.paiement.api.Dtos.PageDto;
import fr.logecampus.paiement.api.Dtos.QuittanceDto;
import fr.logecampus.paiement.application.ProprietesPaiement;
import fr.logecampus.paiement.application.ServiceQuittances;
import fr.logecampus.paiement.domaine.TypePaiement;
import fr.logecampus.paiement.infrastructure.QuittancePdf;
import fr.logecampus.paiement.infrastructure.persistance.QuittanceRepository.Quittance;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Quittances et reçus numérotés (EF-03, EF-37). */
@RestController
@Validated
@RequestMapping("/api/quittances")
@PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT')")
public class QuittanceController {

    private final ServiceQuittances service;
    private final QuittancePdf pdf;
    private final ProprietesPaiement proprietes;

    public QuittanceController(ServiceQuittances service, QuittancePdf pdf, ProprietesPaiement proprietes) {
        this.service = service;
        this.pdf = pdf;
        this.proprietes = proprietes;
    }

    @GetMapping
    public PageDto<QuittanceDto> lister(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) TypePaiement type,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        return Convertisseur.page(service.lister(Convertisseur.utilisateur(jwt), type, page, taille),
                Convertisseur::quittance);
    }

    @GetMapping("/{numero}")
    public QuittanceDto lire(@AuthenticationPrincipal Jwt jwt, @PathVariable String numero) {
        return Convertisseur.quittance(service.lire(Convertisseur.utilisateur(jwt), numero));
    }

    @GetMapping("/{numero}/pdf")
    public ResponseEntity<byte[]> telecharger(@AuthenticationPrincipal Jwt jwt, @PathVariable String numero) {
        Quittance q = service.lire(Convertisseur.utilisateur(jwt), numero);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + q.numero() + ".pdf\"")
                .body(pdf.generer(q, proprietes.fuseau()));
    }
}
