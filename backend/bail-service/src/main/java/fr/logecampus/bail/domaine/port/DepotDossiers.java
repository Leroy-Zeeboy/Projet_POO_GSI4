package fr.logecampus.bail.domaine.port;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.bail.domaine.dossier.Dossier;
import fr.logecampus.bail.domaine.dossier.EtatDossier;

/** Persistance des dossiers de location (EF-28, EF-29). */
public interface DepotDossiers {

    Optional<Dossier> trouver(UUID id);

    void creer(Dossier dossier);

    void mettreAJour(Dossier dossier);

    List<Dossier> deLEtudiant(UUID etudiantId);

    List<Dossier> duBailleur(UUID bailleurId, EtatDossier statut);

    Map<EtatDossier, Long> compterParStatut();
}
