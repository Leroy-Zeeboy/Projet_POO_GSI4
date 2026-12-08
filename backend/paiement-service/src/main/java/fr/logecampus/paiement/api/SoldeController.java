package fr.logecampus.paiement.api;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.paiement.api.Dtos.CompteCollecteDto;
import fr.logecampus.paiement.api.Dtos.EcartDto;
import fr.logecampus.paiement.api.Dtos.EntreeAuditDto;
import fr.logecampus.paiement.api.Dtos.MouvementDto;
import fr.logecampus.paiement.api.Dtos.PageDto;
import fr.logecampus.paiement.api.Dtos.RapprochementDto;
import fr.logecampus.paiement.api.Dtos.SoldeBailleurDto;
import fr.logecampus.paiement.api.Dtos.TransactionDto;
import fr.logecampus.paiement.application.ServiceRapprochement;
import fr.logecampus.paiement.application.ServiceRapprochement.Rapprochement;
import fr.logecampus.paiement.application.ServiceSoldes;
import fr.logecampus.paiement.domaine.NatureEcriture;
import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.StatutPaiement;
import fr.logecampus.paiement.infrastructure.persistance.TransactionRepository.Filtre;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Solde virtuel du bailleur (B08) et compte de collecte (A02). */
@RestController
@Validated
@RequestMapping("/api/soldes")
public class SoldeController {

    private final ServiceSoldes service;
    private final ServiceRapprochement rapprochement;

    public SoldeController(ServiceSoldes service, ServiceRapprochement rapprochement) {
        this.service = service;
        this.rapprochement = rapprochement;
    }

    @GetMapping("/moi")
    @PreAuthorize("hasRole('BAILLEUR')")
    public SoldeBailleurDto monSolde(@AuthenticationPrincipal Jwt jwt) {
        ServiceSoldes.SoldeBailleur s = service.solde(Convertisseur.utilisateur(jwt));
        return new SoldeBailleurDto(s.solde().valeur(), s.numeroRetraitMasque(), s.operateurRetrait(), s.misAJourLe());
    }

    @GetMapping("/moi/mouvements")
    @PreAuthorize("hasRole('BAILLEUR')")
    public PageDto<MouvementDto> mesMouvements(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        return Convertisseur.page(service.mouvements(Convertisseur.utilisateur(jwt), page, taille),
                m -> new MouvementDto(m.id(), m.sens(), m.nature(), m.montantFcfa(), m.logementId(), m.reference(), m.le()));
    }

    @GetMapping("/collecte")
    @PreAuthorize("hasRole('ADMIN')")
    public CompteCollecteDto compteCollecte() {
        ServiceSoldes.CompteCollecte c = service.compteCollecte();
        return new CompteCollecteDto(c.liquidites().valeur(), c.soldesDusBailleurs().valeur(),
                c.encaissementsNets().valeur(), c.misAJourLe());
    }

    @GetMapping("/collecte/transactions")
    @PreAuthorize("hasRole('ADMIN')")
    public PageDto<TransactionDto> transactions(@RequestParam(required = false) NatureEcriture nature,
            @RequestParam(required = false) StatutPaiement statut, @RequestParam(required = false) Operateur operateur,
            @RequestParam(required = false) UUID bailleurId, @RequestParam(required = false) LocalDate du,
            @RequestParam(required = false) LocalDate au,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        Filtre filtre = new Filtre(nature == null ? null : nature.name(), statut == null ? null : statut.name(),
                operateur == null ? null : operateur.name(), bailleurId, du, au);
        return Convertisseur.page(service.transactions(filtre, page, taille),
                t -> new TransactionDto(t.id(), t.nature(), t.montantFcfa(), t.referenceOperateur(), t.operateur(),
                        t.logementId(), t.bailleurId(), t.statut(), t.le()));
    }

    @GetMapping("/collecte/rapprochement")
    @PreAuthorize("hasRole('ADMIN')")
    public RapprochementDto rapprocher(@AuthenticationPrincipal Jwt jwt, @RequestParam LocalDate du,
            @RequestParam LocalDate au) {
        Rapprochement r = rapprochement.rapprocher(du, au, jwt.getSubject());
        return new RapprochementDto(r.du(), r.au(), r.concordantes(), r.ecarts().stream()
                .map(e -> new EcartDto(e.type().name(), e.referenceOperateur(), e.referenceClient(),
                        e.montantGrandLivreFcfa(), e.montantOperateurFcfa()))
                .toList());
    }

    @GetMapping("/collecte/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public PageDto<EntreeAuditDto> audit(@RequestParam(required = false) String action,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        return Convertisseur.page(service.audit(action, page, taille),
                a -> new EntreeAuditDto(a.id(), a.action(), a.acteur(), a.cibleId(), a.montantFcfa(), a.details(), a.le()));
    }
}
