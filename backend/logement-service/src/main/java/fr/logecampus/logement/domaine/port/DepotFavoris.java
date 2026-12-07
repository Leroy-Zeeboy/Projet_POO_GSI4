package fr.logecampus.logement.domaine.port;

import java.util.List;
import java.util.UUID;

/** Favoris de l'étudiant inscrit (EF-20). */
public interface DepotFavoris {

    void ajouter(UUID etudiantId, UUID logementId);

    void retirer(UUID etudiantId, UUID logementId);

    List<UUID> logements(UUID etudiantId);
}
