package fr.logecampus.cite.api;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.logecampus.cite.api.dto.AttributionRequete;
import fr.logecampus.cite.api.dto.CandidatureDto;
import fr.logecampus.cite.api.dto.CreationCandidatureRequete;
import fr.logecampus.cite.api.dto.RejetRequete;
import fr.logecampus.cite.application.FichierRecu;
import fr.logecampus.cite.application.GestionCandidatures;
import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.commun.securite.Roles;

/** E14 et G02 : candidature de l'étudiant, statut et rang indicatif, attribution (EF-50, 51, 53, 55). */
@RestController
@RequestMapping("/api/cite")
class CandidatureController {

    private final GestionCandidatures candidatures;

    CandidatureController(GestionCandidatures candidatures) {
        this.candidatures = candidatures;
    }

    @PostMapping("/sessions/{sessionId}/candidatures")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    CandidatureDto creer(@PathVariable UUID sessionId, @Valid @RequestBody CreationCandidatureRequete requete,
            @AuthenticationPrincipal Jwt jwt) {
        return vue(candidatures.creer(sessionId, jwt.getSubject(), requete.matricule().trim(), requete.niveau(),
                requete.inscriptionActive(), requete.eloignementKm(), requete.situationSociale()));
    }

    @PostMapping(path = "/candidatures/{id}/pieces", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    CandidatureDto ajouterPiece(@PathVariable UUID id, @RequestPart("fichier") MultipartFile fichier,
            @AuthenticationPrincipal Jwt jwt) throws IOException {
        return vue(candidatures.ajouterPiece(id, jwt.getSubject(),
                new FichierRecu(fichier.getOriginalFilename(), fichier.getBytes())));
    }

    @PostMapping("/candidatures/{id}/depot")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    CandidatureDto deposer(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return vue(candidatures.deposer(id, jwt.getSubject()));
    }

    @GetMapping("/candidatures/moi")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    List<CandidatureDto> mesCandidatures(@AuthenticationPrincipal Jwt jwt) {
        return candidatures.mesCandidatures(jwt.getSubject()).stream().map(this::vue).toList();
    }

    @GetMapping("/candidatures/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_CITE', 'ETUDIANT_INSCRIT')")
    CandidatureDto obtenir(@PathVariable UUID id, Authentication authentification) {
        boolean gestionnaire = authentification.getAuthorities().stream()
                .anyMatch(a -> ("ROLE_" + Roles.GESTIONNAIRE_CITE).equals(a.getAuthority()));
        return vue(gestionnaire ? candidatures.obtenir(id)
                : candidatures.obtenirPourEtudiant(id, authentification.getName()));
    }

    @PostMapping("/candidatures/{id}/acceptation")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    CandidatureDto accepter(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return vue(candidatures.accepter(id, jwt.getSubject()));
    }

    @PostMapping("/candidatures/{id}/desistement")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    CandidatureDto desister(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return vue(candidatures.desister(id, jwt.getSubject()));
    }

    @PostMapping("/candidatures/{id}/attribution")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    CandidatureDto attribuer(@PathVariable UUID id, @Valid @RequestBody AttributionRequete requete) {
        return vue(candidatures.attribuer(id, requete.chambre().trim()));
    }

    @PostMapping("/candidatures/{id}/rejet")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    CandidatureDto rejeter(@PathVariable UUID id, @Valid @RequestBody RejetRequete requete) {
        return vue(candidatures.rejeter(id, requete.motif().trim()));
    }

    private CandidatureDto vue(Candidature candidature) {
        return CiteMapper.candidature(candidature, candidatures.rangIndicatif(candidature));
    }
}
