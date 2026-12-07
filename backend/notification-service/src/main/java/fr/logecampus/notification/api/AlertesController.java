package fr.logecampus.notification.api;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.notification.application.ServiceAlertes;
import fr.logecampus.notification.domaine.Alerte;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

/** EF-24 : alertes de l'étudiant sur les nouvelles annonces ; chacun ne voit que les siennes. */
@RestController
@RequestMapping("/api/notifications/alertes")
class AlertesController {

    record DemandeAlerte(@Pattern(regexp = "YAOUNDE_1|DOUALA|DSCHANG|BUEA|SOA") String campus,
            @Pattern(regexp = "CHAMBRE|STUDIO|APPARTEMENT|MINI_CITE") String type,
            @Min(1000) Long loyerMaxFcfa) {
    }

    record AlerteDto(String id, String campus, String type, Long loyerMaxFcfa, Instant creeLe) {
        static AlerteDto depuis(Alerte a) {
            return new AlerteDto(a.id(), a.campus(), a.type(), a.loyerMaxFcfa(), a.creeLe());
        }
    }

    private final ServiceAlertes service;

    AlertesController(ServiceAlertes service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT')")
    List<AlerteDto> lister(@AuthenticationPrincipal Jwt jwt) {
        return service.lister(jwt.getSubject()).stream().map(AlerteDto::depuis).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT')")
    AlerteDto creer(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody DemandeAlerte demande) {
        return AlerteDto.depuis(service.creer(jwt.getSubject(), demande.campus(), demande.type(), demande.loyerMaxFcfa()));
    }

    @DeleteMapping("/{alerteId}")
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT')")
    ResponseEntity<Void> supprimer(@AuthenticationPrincipal Jwt jwt, @PathVariable String alerteId) {
        return service.supprimer(jwt.getSubject(), alerteId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @ExceptionHandler(ServiceAlertes.LimiteAtteinteException.class)
    ProblemDetail limite(ServiceAlertes.LimiteAtteinteException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
