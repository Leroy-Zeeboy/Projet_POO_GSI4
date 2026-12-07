package fr.logecampus.bail.domaine.port;

import java.time.Instant;
import java.util.UUID;

/** Vérification du code de signature par utilisateur-service (EF-34) ; renvoie l'horodatage. */
public interface VerificationOtp {

    Instant consommer(UUID otpId, String code, UUID utilisateurId, UUID bailId);
}
