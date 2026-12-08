package fr.logecampus.logement.domaine.port;

import java.util.UUID;

/** Contrôle immédiat auprès de bail-service : l'étudiant a-t-il visité ce logement ? (EF-32) */
public interface VerificationVisites {

    boolean aVisite(UUID etudiantId, UUID logementId);
}
