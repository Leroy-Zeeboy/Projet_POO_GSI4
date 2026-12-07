package fr.logecampus.bail.domaine.port;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.bail.domaine.visite.EtatVisite;
import fr.logecampus.bail.domaine.visite.Visite;

/** Persistance des visites (EF-25, EF-26). */
public interface DepotVisites {

    Optional<Visite> trouver(UUID id);

    void creer(Visite visite);

    void mettreAJour(Visite visite);

    List<Visite> deLEtudiant(UUID etudiantId);

    List<Visite> duBailleur(UUID bailleurId, EtatVisite statut);

    List<Visite> deLEtudiantPourLogement(UUID etudiantId, UUID logementId);

    Map<EtatVisite, Long> compterParStatut();
}
