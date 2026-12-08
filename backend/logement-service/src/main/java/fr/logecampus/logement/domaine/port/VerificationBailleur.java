package fr.logecampus.logement.domaine.port;

import java.util.UUID;

/** Contrôle immédiat auprès d'utilisateur-service : le bailleur est-il validé ? (RG-03) */
public interface VerificationBailleur {

    boolean peutPublier(UUID bailleurId);
}
