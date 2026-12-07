package fr.logecampus.utilisateur.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.utilisateur.application.Page;
import fr.logecampus.utilisateur.application.ServiceAdministration;
import fr.logecampus.utilisateur.domaine.audit.EntreeAudit;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Journal d'audit (EF-60) et indicateurs du tableau de bord (EF-59), pour l'administrateur. */
@RestController
@RequestMapping("/api/comptes")
@Validated
class ControleurAdministration {

    private final ServiceAdministration service;

    ControleurAdministration(ServiceAdministration service) {
        this.service = service;
    }

    @GetMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.PageReponse<Dtos.EntreeJournal> journal(@RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        Page<EntreeAudit> resultat = service.journal(page, taille);
        return new Dtos.PageReponse<>(resultat.contenu().stream()
                .map(e -> new Dtos.EntreeJournal(e.id(), e.action(), e.acteurId(), e.cibleId(), e.motif(), e.survenuLe()))
                .toList(), resultat.page(), resultat.taille(), resultat.total());
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.Statistiques statistiques() {
        ServiceAdministration.Statistiques stats = service.statistiques();
        return new Dtos.Statistiques(stats.bailleursParStatut(), stats.etudiantsParStatut());
    }
}
