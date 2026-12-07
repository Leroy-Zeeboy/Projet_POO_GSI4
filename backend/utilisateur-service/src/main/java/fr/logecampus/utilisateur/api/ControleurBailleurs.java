package fr.logecampus.utilisateur.api;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import fr.logecampus.utilisateur.application.Fichier;
import fr.logecampus.utilisateur.application.Page;
import fr.logecampus.utilisateur.application.ServiceComptesBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.bailleur.EtatBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.IdentiteBailleur;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Compte bailleur (B01, B02) et file de validation de l'administrateur (A01, A03). */
@RestController
@RequestMapping("/api/comptes/bailleurs")
@Validated
class ControleurBailleurs {

    private final ServiceComptesBailleur service;

    ControleurBailleurs(ServiceComptesBailleur service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    // EF-05 : tout compte ETUDIANT ou BAILLEUR peut déposer un dossier, sauf un étudiant déjà inscrit (500 FCFA).
    @PreAuthorize("hasAnyRole('ETUDIANT', 'BAILLEUR') and !hasRole('ETUDIANT_INSCRIT')")
    Dtos.CompteBailleur creer(@AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute DemandeCompteBailleur demande) {
        return Mappeur.compte(service.creerCompte(UtilisateurConnecte.id(jwt), identite(demande),
                fichier(demande.pieceIdentite()), fichier(demande.preuvePropriete())));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.PageReponse<Dtos.DossierBailleur> fileDeValidation(@RequestParam(required = false) EtatBailleur statut,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        Page<Bailleur> resultat = service.fileDeValidation(statut, page, taille);
        return new Dtos.PageReponse<>(resultat.contenu().stream()
                .map(b -> Mappeur.dossier(b, service.pieces(b.id()))).toList(),
                resultat.page(), resultat.taille(), resultat.total());
    }

    @GetMapping("/moi")
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.CompteBailleur moi(@AuthenticationPrincipal Jwt jwt) {
        return Mappeur.compte(service.lire(UtilisateurConnecte.id(jwt)));
    }

    @PutMapping(path = "/moi", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('BAILLEUR')")
    Dtos.CompteBailleur soumettreANouveau(@AuthenticationPrincipal Jwt jwt,
            @Valid @ModelAttribute DemandeCompteBailleur demande) {
        return Mappeur.compte(service.soumettreANouveau(UtilisateurConnecte.id(jwt), identite(demande),
                fichier(demande.pieceIdentite()), fichier(demande.preuvePropriete())));
    }

    @GetMapping("/{bailleurId}")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.DossierBailleur dossier(@PathVariable UUID bailleurId) {
        return Mappeur.dossier(service.lire(bailleurId), service.pieces(bailleurId));
    }

    @GetMapping("/{bailleurId}/pieces/{pieceId}/url")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.UrlPiece urlPiece(@PathVariable UUID bailleurId, @PathVariable UUID pieceId) {
        ServiceComptesBailleur.UrlSignee url = service.urlPiece(bailleurId, pieceId);
        return new Dtos.UrlPiece(url.url(), url.expireLe());
    }

    @PostMapping("/{bailleurId}/decision")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.CompteBailleur decider(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailleurId,
            @Valid @RequestBody Dtos.DecisionBailleur decision) {
        return Mappeur.compte(service.decider(bailleurId, decision.decision(), decision.motif(),
                UtilisateurConnecte.id(jwt)));
    }

    @PostMapping("/{bailleurId}/suspension")
    @PreAuthorize("hasRole('ADMIN')")
    Dtos.CompteBailleur suspendre(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID bailleurId,
            @Valid @RequestBody Dtos.DemandeSuspension demande) {
        return Mappeur.compte(service.suspendre(bailleurId, demande.motif(), UtilisateurConnecte.id(jwt)));
    }

    private static IdentiteBailleur identite(DemandeCompteBailleur d) {
        return new IdentiteBailleur(d.nomComplet(), d.telephoneRetrait(), d.operateurRetrait(), d.typePiece(),
                d.numeroPiece(), d.adresse());
    }

    private static Fichier fichier(MultipartFile fichier) {
        try {
            return new Fichier(fichier.getOriginalFilename(), fichier.getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
