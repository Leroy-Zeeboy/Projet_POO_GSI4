package fr.logecampus.utilisateur.domaine.port;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.utilisateur.domaine.etudiant.EtatInscription;
import fr.logecampus.utilisateur.domaine.etudiant.Etudiant;

/** Persistance des profils étudiants. */
public interface DepotEtudiants {

    Optional<Etudiant> trouver(UUID id);

    void creer(Etudiant etudiant);

    void mettreAJour(Etudiant etudiant);

    Map<EtatInscription, Long> compterParStatut();
}
