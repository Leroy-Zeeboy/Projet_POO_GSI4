package fr.logecampus.maintenance.domaine;

import java.util.Optional;

/** Contrôle immédiat du bail actif auprès de bail-service (RG-13). */
public interface VerificationBail {

    /**
     * @return le bail actif, ou vide si l'étudiant n'en a pas
     * @throws ServiceIndisponibleException si bail-service ne répond pas
     */
    Optional<BailActif> bailActif(String etudiantId);
}
