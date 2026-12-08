package fr.logecampus.bail.api;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

import fr.logecampus.bail.application.Fichier;
import fr.logecampus.bail.application.ServiceBaux;
import fr.logecampus.bail.domaine.bail.NatureEtatDesLieux;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** E10, B07 : bail, PDF, signature OTP, états des lieux, résiliation, fin (EF-33, 34, 42, 43, 54). */
@RestController
@RequestMapping("/api/baux")
class ControleurBaux {

    private final ServiceBaux baux;

    ControleurBaux(ServiceBaux baux) {
        this.baux = baux;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.Bail preparer(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dtos.DemandeBail demande) {
        long penalite = demande.penaliteRetardFcfa() == null ? 0 : demande.penaliteRetardFcfa();
        return Mappeur.bail(baux.preparer(UtilisateurConnecte.id(jwt), demande.dossierId(), demande.dureeMois(),
                demande.dateDebut(), penalite));
    }

    @GetMapping("/miens")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    List<Dtos.Bail> miens(@AuthenticationPrincipal Jwt jwt) {
        return baux.mesBaux(UtilisateurConnecte.id(jwt)).stream().map(Mappeur::bail).toList();
    }

    @GetMapping("/{bailId}")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    Dtos.Bail lire(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId) {
        return Mappeur.bail(baux.lire(bailId, UtilisateurConnecte.id(jwt)));
    }

    @GetMapping("/{bailId}/pdf")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    ResponseEntity<byte[]> pdf(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"bail-" + bailId + ".pdf\"")
                .body(baux.pdf(bailId, UtilisateurConnecte.id(jwt)));
    }

    @PostMapping("/{bailId}/envoi-signature")
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.Bail envoyerEnSignature(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId) {
        return Mappeur.bail(baux.envoyerEnSignature(bailId, UtilisateurConnecte.id(jwt)));
    }

    @PostMapping("/{bailId}/signature")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    Dtos.Bail signer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId,
            @Valid @RequestBody Dtos.DemandeSignature demande) {
        return Mappeur.bail(baux.signer(bailId, UtilisateurConnecte.id(jwt), demande.otpId(), demande.code()));
    }

    /** E10 : consultation des états des lieux par l'une ou l'autre partie (photos en URL signée). */
    @GetMapping("/{bailId}/etats-des-lieux")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    List<Dtos.EtatDesLieux> etatsDesLieux(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId) {
        return baux.etatsDesLieux(bailId, UtilisateurConnecte.id(jwt)).stream()
                .map(e -> Mappeur.etatDesLieux(e, baux::urlPhoto)).toList();
    }

    @PostMapping(path = "/{bailId}/etats-des-lieux", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.EtatDesLieux enregistrerEtatDesLieux(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId,
            @RequestParam NatureEtatDesLieux nature,
            @RequestParam(required = false) @Size(max = 2000) String observations,
            @RequestParam(defaultValue = "0") @PositiveOrZero long degradationsFcfa, @RequestParam Instant realiseLe,
            @RequestPart(name = "photos", required = false) List<MultipartFile> photos) throws IOException {
        List<Fichier> fichiers = new ArrayList<>();
        for (MultipartFile photo : photos == null ? List.<MultipartFile>of() : photos) {
            fichiers.add(new Fichier(photo.getOriginalFilename(), photo.getBytes()));
        }
        return Mappeur.etatDesLieux(baux.enregistrerEtatDesLieux(bailId, UtilisateurConnecte.id(jwt), nature,
                observations, degradationsFcfa, realiseLe, fichiers), baux::urlPhoto);
    }

    /** EF-43 : résiliation anticipée, date d'effet au plus tôt à la fin du préavis (configuration). */
    @PostMapping("/{bailId}/resiliation")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    Dtos.Bail resilier(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId,
            @RequestBody(required = false) Dtos.DemandeResiliation demande) {
        return Mappeur.bail(baux.demanderResiliation(bailId, UtilisateurConnecte.id(jwt),
                demande == null ? null : demande.dateSouhaitee()));
    }

    @PostMapping("/{bailId}/fin")
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.Bail terminer(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailId,
            @Valid @RequestBody Dtos.DemandeFin demande) {
        return Mappeur.bail(baux.terminer(bailId, UtilisateurConnecte.id(jwt), demande.dateSortie()));
    }
}
