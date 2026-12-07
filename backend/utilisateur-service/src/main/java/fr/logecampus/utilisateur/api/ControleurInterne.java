package fr.logecampus.utilisateur.api;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.utilisateur.application.ServiceComptesBailleur;
import fr.logecampus.utilisateur.application.ServiceOtp;
import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import jakarta.validation.Valid;

/**
 * Contrôles synchrones entre services (OpenFeign + Consul), non routés par la passerelle.
 * Le jeton de l'appelant est relayé par le service qui appelle.
 */
@RestController
@RequestMapping("/interne")
class ControleurInterne {

    private final ServiceComptesBailleur bailleurs;
    private final ServiceOtp otp;

    ControleurInterne(ServiceComptesBailleur bailleurs, ServiceOtp otp) {
        this.bailleurs = bailleurs;
        this.otp = otp;
    }

    /** RG-03, RG-16 : logement-service vérifie le compte avant toute publication. */
    @GetMapping("/bailleurs/{bailleurId}/validation")
    @PreAuthorize("isAuthenticated()")
    Dtos.ValidationBailleur validation(@PathVariable UUID bailleurId) {
        Bailleur bailleur = bailleurs.lire(bailleurId);
        return new Dtos.ValidationBailleur(bailleur.id(), bailleur.etat(), bailleur.peutPublier());
    }

    /** EF-34 : bail-service fait vérifier le code de signature ; renvoie l'horodatage. */
    @PostMapping("/otp/{otpId}/consommation")
    @PreAuthorize("isAuthenticated()")
    Dtos.OtpVerifie consommer(@PathVariable UUID otpId, @Valid @RequestBody Dtos.ConsommationOtp demande) {
        return new Dtos.OtpVerifie(otpId, otp.consommer(otpId, demande.code(), demande.utilisateurId(),
                demande.finalite(), demande.referenceObjet()));
    }
}
