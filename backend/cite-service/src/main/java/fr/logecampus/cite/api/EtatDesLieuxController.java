package fr.logecampus.cite.api;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.logecampus.cite.api.dto.ChambreRemiseDto;
import fr.logecampus.cite.api.dto.ConstatsRequete;
import fr.logecampus.cite.api.dto.EtatDesLieuxDto;
import fr.logecampus.cite.api.dto.OuvertureEtatDesLieuxRequete;
import fr.logecampus.cite.application.FichierRecu;
import fr.logecampus.cite.application.GestionEtatsDesLieux;
import fr.logecampus.cite.application.GestionSessions;
import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieux;
import fr.logecampus.cite.domaine.etatdeslieux.TypeEtatDesLieux;
import fr.logecampus.commun.argent.MontantFcfa;

/** G03 : états des lieux d'entrée et de sortie, photos, restitution de la caution (EF-54). */
@RestController
@RequestMapping("/api/cite")
class EtatDesLieuxController {

    private final GestionEtatsDesLieux etatsDesLieux;
    private final GestionSessions sessions;

    EtatDesLieuxController(GestionEtatsDesLieux etatsDesLieux, GestionSessions sessions) {
        this.etatsDesLieux = etatsDesLieux;
        this.sessions = sessions;
    }

    @GetMapping("/sessions/{sessionId}/etats-des-lieux")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    List<ChambreRemiseDto> chambresRemises(@PathVariable UUID sessionId) {
        long caution = sessions.obtenir(sessionId).caution().valeur();
        List<Candidature> remises = etatsDesLieux.chambresRemises(sessionId);
        Map<String, EtatDesLieux> parCle = etatsDesLieux
                .parCandidatures(remises.stream().map(Candidature::id).toList()).stream()
                .collect(Collectors.toMap(e -> e.candidatureId() + e.type().name(), Function.identity()));
        return remises.stream()
                .map(c -> new ChambreRemiseDto(c.id(), c.matricule(), c.chambre(), c.accepteeLe(), caution,
                        CiteMapper.etatDesLieux(parCle.get(c.id() + TypeEtatDesLieux.ENTREE.name())),
                        CiteMapper.etatDesLieux(parCle.get(c.id() + TypeEtatDesLieux.SORTIE.name()))))
                .toList();
    }

    @PostMapping("/candidatures/{candidatureId}/etats-des-lieux")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    EtatDesLieuxDto ouvrir(@PathVariable UUID candidatureId, @Valid @RequestBody OuvertureEtatDesLieuxRequete requete) {
        return CiteMapper.etatDesLieux(etatsDesLieux.ouvrir(candidatureId, requete.type()));
    }

    @GetMapping("/etats-des-lieux/{id}")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    EtatDesLieuxDto obtenir(@PathVariable UUID id) {
        return CiteMapper.etatDesLieux(etatsDesLieux.obtenir(id));
    }

    @PutMapping("/etats-des-lieux/{id}/elements")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    EtatDesLieuxDto renseigner(@PathVariable UUID id, @Valid @RequestBody ConstatsRequete requete) {
        return CiteMapper.etatDesLieux(etatsDesLieux.renseigner(id, requete.elements().stream()
                .map(c -> new GestionEtatsDesLieux.Constat(c.code(), c.etat(), c.commentaire(),
                        c.retenueFcfa() == null ? MontantFcfa.ZERO : MontantFcfa.de(c.retenueFcfa())))
                .toList()));
    }

    @PostMapping(path = "/etats-des-lieux/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    EtatDesLieuxDto ajouterPhoto(@PathVariable UUID id, @RequestPart("fichier") MultipartFile fichier)
            throws IOException {
        return CiteMapper.etatDesLieux(etatsDesLieux.ajouterPhoto(id,
                new FichierRecu(fichier.getOriginalFilename(), fichier.getBytes())));
    }

    @PostMapping("/etats-des-lieux/{id}/signature")
    @PreAuthorize("hasRole('GESTIONNAIRE_CITE')")
    EtatDesLieuxDto signer(@PathVariable UUID id) {
        return CiteMapper.etatDesLieux(etatsDesLieux.signer(id));
    }
}
