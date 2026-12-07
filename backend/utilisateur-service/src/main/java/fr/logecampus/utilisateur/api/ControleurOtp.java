package fr.logecampus.utilisateur.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.utilisateur.application.ServiceOtp;
import jakarta.validation.Valid;

/** Codes à usage unique envoyés par SMS et par e-mail (EF-04, EF-34). Débit limité par la passerelle. */
@RestController
@RequestMapping("/api/comptes/otp")
class ControleurOtp {

    private final ServiceOtp service;

    ControleurOtp(ServiceOtp service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT', 'BAILLEUR')")
    Dtos.OtpEnvoye demander(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dtos.DemandeOtp demande) {
        ServiceOtp.OtpEnvoye envoye = service.demander(UtilisateurConnecte.id(jwt), demande.finalite(),
                demande.referenceObjet(), jwt.getClaimAsString("phone_number"), jwt.getClaimAsString("email"));
        return new Dtos.OtpEnvoye(envoye.otpId(), envoye.expireLe(), envoye.canaux());
    }

    @PostMapping("/{otpId}/verification")
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ETUDIANT_INSCRIT', 'BAILLEUR')")
    Dtos.OtpVerifie verifier(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID otpId,
            @Valid @RequestBody Dtos.VerificationOtp verification) {
        return new Dtos.OtpVerifie(otpId, service.verifier(otpId, verification.code(), UtilisateurConnecte.id(jwt)));
    }
}
