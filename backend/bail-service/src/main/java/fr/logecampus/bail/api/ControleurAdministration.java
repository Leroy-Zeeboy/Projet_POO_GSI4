package fr.logecampus.bail.api;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.bail.application.ServiceStatistiques;

/** A04 : indicateurs de location (EF-59). */
@RestController
class ControleurAdministration {

    private final ServiceStatistiques statistiques;

    ControleurAdministration(ServiceStatistiques statistiques) {
        this.statistiques = statistiques;
    }

    @GetMapping("/api/baux/stats")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.Statistiques stats() {
        ServiceStatistiques.Statistiques s = statistiques.calculer();
        return new Dtos.Statistiques(s.visitesParStatut(), s.dossiersParStatut(), s.reservationsParStatut(),
                s.bauxParStatut());
    }
}
