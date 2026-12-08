package fr.logecampus.logement.domaine.port;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.Campus;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.annonce.Photo;

/** Persistance des annonces et de leurs photos. */
public interface DepotAnnonces {

    Optional<Annonce> trouver(UUID id);

    void creer(Annonce annonce);

    /** Verrou optimiste sur la version ; lève une ConflitException si l'annonce a changé entre-temps. */
    void mettreAJour(Annonce annonce);

    /** EF-12 : annonces du bailleur, statut nul = toutes. */
    List<Annonce> duBailleur(UUID bailleurId, EtatAnnonce statut);

    List<Annonce> parIdentifiants(List<UUID> ids);

    List<Photo> photos(UUID logementId);

    void ajouterPhoto(Photo photo);

    void supprimerPhoto(UUID photoId);

    Optional<Photo> photo(UUID photoId);

    void enregistrerTailles(UUID photoId, String cleVignette, String cleMoyenne);

    Map<EtatAnnonce, Long> compterParStatut();

    /** Loyer mensuel moyen des annonces non archivées, arrondi au franc (EF-59). */
    Map<Campus, Long> loyerMoyenParCampus();
}
