package fr.logecampus.maintenance.api;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.logecampus.maintenance.application.ServiceIncidents;
import fr.logecampus.maintenance.domaine.Photo;
import fr.logecampus.maintenance.domaine.StatutIncident;
import fr.logecampus.maintenance.domaine.TypeIncident;

/** Incidents : signalement (E13), suivi (E12), traitement par le bailleur (B09), indicateurs (A04). */
@RestController
@RequestMapping("/api/incidents")
@Validated
class IncidentController {

    private static final String LOCATAIRE = "hasAnyRole('ETUDIANT','ETUDIANT_INSCRIT')";
    private static final String BAILLEUR = "hasRole('BAILLEUR')";

    private final ServiceIncidents service;

    IncidentController(ServiceIncidents service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(LOCATAIRE)
    IncidentReponse signaler(@AuthenticationPrincipal Jwt jwt,
            @RequestParam @NotNull(message = "Le type est obligatoire.") TypeIncident type,
            @RequestParam @NotBlank(message = "La description est obligatoire.")
            @Size(min = 5, max = 1000, message = "La description fait entre 5 et 1000 caractères.") String description,
            @RequestPart(required = false) MultipartFile photo) {
        return IncidentReponse.depuis(service.signaler(jwt.getSubject(), type, description, octets(photo)));
    }

    @GetMapping("/miens")
    @PreAuthorize(LOCATAIRE)
    List<IncidentReponse> mesIncidents(@AuthenticationPrincipal Jwt jwt) {
        return service.mesIncidents(jwt.getSubject()).stream().map(IncidentReponse::depuis).toList();
    }

    @GetMapping("/recus")
    @PreAuthorize(BAILLEUR)
    List<IncidentReponse> incidentsRecus(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) StatutIncident statut) {
        return service.incidentsRecus(jwt.getSubject(), statut).stream().map(IncidentReponse::depuis).toList();
    }

    @GetMapping("/indicateurs")
    @PreAuthorize("hasRole('ADMIN')")
    IndicateursReponse indicateurs() {
        ServiceIncidents.Indicateurs i = service.indicateurs();
        return new IndicateursReponse(i.incidentsOuverts(), i.delaiMoyenResolutionMinutes());
    }

    @GetMapping("/{incidentId}")
    @PreAuthorize("hasAnyRole('ETUDIANT','ETUDIANT_INSCRIT','BAILLEUR')")
    IncidentReponse lire(@AuthenticationPrincipal Jwt jwt, @PathVariable String incidentId) {
        return IncidentReponse.depuis(service.lire(incidentId, jwt.getSubject()));
    }

    @GetMapping("/{incidentId}/photo")
    @PreAuthorize("hasAnyRole('ETUDIANT','ETUDIANT_INSCRIT','BAILLEUR')")
    ResponseEntity<byte[]> photo(@AuthenticationPrincipal Jwt jwt, @PathVariable String incidentId) {
        Photo photo = service.photo(incidentId, jwt.getSubject());
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.typeMime())).body(photo.contenu());
    }

    @PostMapping("/{incidentId}/planification")
    @PreAuthorize(BAILLEUR)
    IncidentReponse planifier(@AuthenticationPrincipal Jwt jwt, @PathVariable String incidentId,
            @Valid @RequestBody PlanificationRequete requete) {
        return IncidentReponse.depuis(
                service.planifier(incidentId, jwt.getSubject(), requete.reponse(), requete.dateIntervention()));
    }

    @PostMapping("/{incidentId}/resolution")
    @PreAuthorize(BAILLEUR)
    IncidentReponse resoudre(@AuthenticationPrincipal Jwt jwt, @PathVariable String incidentId,
            @Valid @RequestBody(required = false) ResolutionRequete requete) {
        return IncidentReponse.depuis(
                service.resoudre(incidentId, jwt.getSubject(), requete == null ? null : requete.reponse()));
    }

    @PostMapping("/{incidentId}/confirmation")
    @PreAuthorize(LOCATAIRE)
    IncidentReponse confirmer(@AuthenticationPrincipal Jwt jwt, @PathVariable String incidentId) {
        return IncidentReponse.depuis(service.confirmer(incidentId, jwt.getSubject()));
    }

    @PostMapping("/{incidentId}/reouverture")
    @PreAuthorize(LOCATAIRE)
    IncidentReponse rouvrir(@AuthenticationPrincipal Jwt jwt, @PathVariable String incidentId,
            @Valid @RequestBody ReouvertureRequete requete) {
        return IncidentReponse.depuis(service.rouvrir(incidentId, jwt.getSubject(), requete.motif()));
    }

    private static byte[] octets(MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            return null;
        }
        try {
            return fichier.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
