package fr.logecampus.cite.api;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.cite.api.dto.CandidatureDto;
import fr.logecampus.cite.api.dto.CreationSessionRequete;
import fr.logecampus.cite.api.dto.LigneClassementDto;
import fr.logecampus.cite.api.dto.SessionDto;
import fr.logecampus.cite.application.GestionCandidatures;
import fr.logecampus.cite.application.GestionSessions;
import fr.logecampus.commun.argent.MontantFcfa;

/** G01, G02 et E14 : sessions de candidatures, classement et liste d'attente (EF-49, 52, 55). */
@RestController
@RequestMapping("/api/cite/sessions")
class SessionController {

    private final GestionSessions sessions;
    private final GestionCandidatures candidatures;

    SessionController(GestionSessions sessions, GestionCandidatures candidatures) {
        this.sessions = sessions;
        this.candidatures = candidatures;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    SessionDto creer(@Valid @RequestBody CreationSessionRequete requete) {
        return CiteMapper.session(sessions.creer(requete.residence().trim(), requete.anneeAcademique(),
                requete.chambresDisponibles(), MontantFcfa.de(requete.cautionFcfa())));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_CITE', 'ETUDIANT_INSCRIT')")
    List<SessionDto> lister() {
        return sessions.lister().stream().map(CiteMapper::session).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('GESTIONNAIRE_CITE', 'ETUDIANT_INSCRIT')")
    SessionDto obtenir(@PathVariable UUID id) {
        return CiteMapper.session(sessions.obtenir(id));
    }

    @PostMapping("/{id}/ouverture")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    SessionDto ouvrir(@PathVariable UUID id) {
        return CiteMapper.session(sessions.ouvrir(id));
    }

    @PostMapping("/{id}/cloture")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    SessionDto cloturer(@PathVariable UUID id) {
        return CiteMapper.session(sessions.cloturer(id));
    }

    @GetMapping("/{id}/classement")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    List<LigneClassementDto> classement(@PathVariable UUID id) {
        return sessions.classement(id).stream().map(CiteMapper::ligne).toList();
    }

    @PostMapping("/{id}/classement/validation")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    List<LigneClassementDto> validerListe(@PathVariable UUID id) {
        return sessions.validerListe(id).stream().map(CiteMapper::ligne).toList();
    }

    @GetMapping("/{id}/liste-attente")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    List<CandidatureDto> listeAttente(@PathVariable UUID id) {
        return candidatures.listeAttente(id).stream()
                .map(c -> CiteMapper.candidature(c, candidatures.rangIndicatif(c)))
                .toList();
    }
}
