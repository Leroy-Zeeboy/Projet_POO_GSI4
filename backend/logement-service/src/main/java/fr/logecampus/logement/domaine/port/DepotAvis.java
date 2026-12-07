package fr.logecampus.logement.domaine.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.logement.domaine.avis.Avis;

/** Avis des locataires (EF-08) ; le bail avec le bailleur est connu par bail.signe (RG-17). */
public interface DepotAvis {

    void creer(Avis avis);

    void mettreAJour(Avis avis);

    Optional<Avis> trouver(UUID id);

    boolean existe(UUID logementId, UUID etudiantId);

    /** Avis affichés d'un logement, du plus récent au plus ancien. */
    List<Avis> affichesDuLogement(UUID logementId);

    List<Avis> affichesDuBailleur(UUID bailleurId);

    List<Avis> signales();

    /** RG-17 : l'étudiant a-t-il signé un bail avec ce bailleur ? */
    boolean aEuUnBail(UUID etudiantId, UUID bailleurId);
}
