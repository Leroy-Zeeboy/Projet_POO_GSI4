package fr.logecampus.utilisateur.domaine.port;

import java.time.Instant;
import java.util.Set;

import fr.logecampus.utilisateur.domaine.otp.CanalOtp;
import fr.logecampus.utilisateur.domaine.otp.FinaliteOtp;

/**
 * Envoi d'un code par SMS et par e-mail (EF-34). Intégration externe derrière une interface du domaine,
 * avec une implémentation simulée en DEV et TEST.
 */
public interface EnvoiOtp {

    /** Renvoie les canaux effectivement utilisés. */
    Set<CanalOtp> envoyer(String telephone, String email, String code, FinaliteOtp finalite, Instant expireLe);
}
