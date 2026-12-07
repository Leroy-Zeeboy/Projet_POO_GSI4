package fr.logecampus.bail.domaine.port;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.bail.domaine.bail.Bail;
import fr.logecampus.bail.domaine.bail.EtatBail;
import fr.logecampus.bail.domaine.bail.EtatDesLieux;

/** Persistance des baux et états des lieux (EF-33, EF-34, EF-54). */
public interface DepotBaux {

    Optional<Bail> trouver(UUID id);

    void creer(Bail bail);

    void mettreAJour(Bail bail);

    List<Bail> duUtilisateur(UUID utilisateurId);

    /** RG-07 : bail signé, actif ou en retard sur ce logement. */
    boolean enCoursSurLogement(UUID logementId);

    /** Bail signé en attente de caution pour cet étudiant et ce logement (RG-08). */
    Optional<Bail> signeSansCaution(UUID logementId, UUID etudiantId);

    /** RG-13 : bail actif ou en retard de l'étudiant. */
    Optional<Bail> enCoursDeLEtudiant(UUID etudiantId);

    List<EtatDesLieux> etatsDesLieux(UUID bailId);

    void ajouterEtatDesLieux(EtatDesLieux etatDesLieux);

    Map<EtatBail, Long> compterParStatut();
}
