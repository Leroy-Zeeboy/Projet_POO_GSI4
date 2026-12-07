package fr.logecampus.utilisateur.domaine.port;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.bailleur.EtatBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.PieceJustificative;

/** Persistance des comptes bailleurs et de leurs pièces. */
public interface DepotBailleurs {

    Optional<Bailleur> trouver(UUID id);

    void creer(Bailleur bailleur);

    /** Verrou optimiste sur la version ; lève une ConflitException si le compte a changé entre-temps. */
    void mettreAJour(Bailleur bailleur);

    /** File de validation : du plus ancien au plus récent (EF-56). Statut nul = tous. */
    List<Bailleur> lister(EtatBailleur statut, int page, int taille);

    long compter(EtatBailleur statut);

    Map<EtatBailleur, Long> compterParStatut();

    void ajouterPiece(PieceJustificative piece);

    List<PieceJustificative> pieces(UUID bailleurId);
}
