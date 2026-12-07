package fr.logecampus.paiement.api;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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

import fr.logecampus.paiement.api.Dtos.DecompteCautionDto;
import fr.logecampus.paiement.api.Dtos.DemandePaiementDto;
import fr.logecampus.paiement.api.Dtos.EcheancierDto;
import fr.logecampus.paiement.api.Dtos.PageDto;
import fr.logecampus.paiement.api.Dtos.PaiementDto;
import fr.logecampus.paiement.application.DemandePaiement;
import fr.logecampus.paiement.application.Resultat;
import fr.logecampus.paiement.application.ServiceCaution;
import fr.logecampus.paiement.application.ServiceEcheancier;
import fr.logecampus.paiement.application.ServicePaiements;
import fr.logecampus.paiement.domaine.Paiement;
import fr.logecampus.paiement.domaine.StatutPaiement;
import fr.logecampus.paiement.domaine.TypePaiement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Paiements de l'étudiant (E02, E04, E05, E11). Aucun endpoint client ne confirme un paiement (RG-09). */
@RestController
@Validated
@RequestMapping("/api/paiements")
public class PaiementController {

    private static final String ETUDIANT = "hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT')";

    private final ServicePaiements service;
    private final ServiceEcheancier echeancier;
    private final ServiceCaution caution;

    public PaiementController(ServicePaiements service, ServiceEcheancier echeancier, ServiceCaution caution) {
        this.service = service;
        this.echeancier = echeancier;
        this.caution = caution;
    }

    @PostMapping
    @PreAuthorize(ETUDIANT)
    public ResponseEntity<PaiementDto> creer(@AuthenticationPrincipal Jwt jwt,
            @RequestHeader("Idempotency-Key") UUID cle, @Valid @RequestBody DemandePaiementDto d) {
        Resultat<Paiement> r = service.creer(Convertisseur.utilisateur(jwt), new DemandePaiement(d.type(), d.operateur(),
                d.numeroPayeur(), d.nomComplet(), d.logementId(), d.bailId(), d.periode()), cle);
        PaiementDto dto = Convertisseur.paiement(r.valeur());
        if (!r.nouveau()) {
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.accepted().location(URI.create("/api/paiements/" + dto.id())).body(dto);
    }

    @GetMapping
    @PreAuthorize(ETUDIANT)
    public PageDto<PaiementDto> lister(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) TypePaiement type, @RequestParam(required = false) StatutPaiement statut,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        return Convertisseur.page(service.lister(Convertisseur.utilisateur(jwt), type, statut, page, taille),
                Convertisseur::paiement);
    }

    @GetMapping("/{paiementId}")
    @PreAuthorize(ETUDIANT)
    public PaiementDto lire(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID paiementId) {
        return Convertisseur.paiement(service.lire(Convertisseur.utilisateur(jwt), paiementId));
    }

    @GetMapping("/echeances")
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT', 'BAILLEUR')")
    public EcheancierDto echeancier(@AuthenticationPrincipal Jwt jwt, @RequestParam UUID bailId) {
        return Convertisseur.echeancier(echeancier.lire(bailId, Convertisseur.utilisateur(jwt)));
    }

    @GetMapping("/cautions/{bailId}/decompte")
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT', 'BAILLEUR')")
    public DecompteCautionDto decompte(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId) {
        return Convertisseur.decompte(caution.decompte(bailId, Convertisseur.utilisateur(jwt)));
    }

    @GetMapping(value = "/export", produces = "text/csv")
    @PreAuthorize(ETUDIANT)
    public ResponseEntity<byte[]> exporter(@AuthenticationPrincipal Jwt jwt) {
        byte[] csv = service.exporter(Convertisseur.utilisateur(jwt)).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"mes-paiements.csv\"")
                .body(csv);
    }
}
