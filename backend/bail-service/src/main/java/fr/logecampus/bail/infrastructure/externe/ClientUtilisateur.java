package fr.logecampus.bail.infrastructure.externe;

import java.time.Instant;
import java.util.UUID;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** utilisateur-service, contrat /interne/otp/{otpId}/consommation. */
@FeignClient(name = "utilisateur-service", url = "${logecampus.services.utilisateur:}")
interface ClientUtilisateur {

    @PostMapping("/interne/otp/{otpId}/consommation")
    OtpVerifie consommer(@PathVariable UUID otpId, @RequestBody Consommation demande);

    record Consommation(String code, UUID utilisateurId, String finalite, UUID referenceObjet) {
    }

    record OtpVerifie(UUID otpId, Instant verifieLe) {
    }
}
