package fr.logecampus.utilisateur.domaine.port;

import java.util.Optional;
import java.util.UUID;

import fr.logecampus.utilisateur.domaine.otp.CodeOtp;

/** Persistance des codes à usage unique (haché seulement). */
public interface DepotOtp {

    Optional<CodeOtp> trouver(UUID id);

    void creer(CodeOtp code);

    /** Enregistre les essais restants et la consommation. */
    void mettreAJour(CodeOtp code);
}
