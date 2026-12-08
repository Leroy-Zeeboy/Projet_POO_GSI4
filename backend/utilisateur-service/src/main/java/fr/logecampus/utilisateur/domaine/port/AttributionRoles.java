package fr.logecampus.utilisateur.domaine.port;

import java.util.UUID;

/** Attribution du rôle Keycloak ETUDIANT_INSCRIT après inscription confirmée (EF-03). */
public interface AttributionRoles {

    void attribuerEtudiantInscrit(UUID etudiantId);

    /** EF-05 : le dépôt du dossier bailleur remplace le rôle ETUDIANT par BAILLEUR. */
    void devenirBailleur(UUID utilisateurId);
}
