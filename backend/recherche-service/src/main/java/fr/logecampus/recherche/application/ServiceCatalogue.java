package fr.logecampus.recherche.application;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fr.logecampus.recherche.domaine.Campus;
import fr.logecampus.recherche.domaine.Conseil;
import fr.logecampus.recherche.domaine.Conseils;
import fr.logecampus.recherche.domaine.CritereRecherche;
import fr.logecampus.recherche.infrastructure.AnnonceDocument;
import fr.logecampus.recherche.infrastructure.IndexAnnonces;

/** Recherche dans le catalogue (EF-01, EF-17 à EF-19, EF-22, EF-23). */
@Service
public class ServiceCatalogue {

    public static final int POINTS_MAX = 500;

    public record Page(List<AnnonceDocument> annonces, int page, int taille, long total, List<Conseil> conseils) {
    }

    public record CampusResume(Campus campus, long nombreAnnonces) {
    }

    public record Carte(List<AnnonceDocument> points, boolean tronque) {
    }

    private final IndexAnnonces index;

    public ServiceCatalogue(IndexAnnonces index) {
        this.index = index;
    }

    public Page rechercher(CritereRecherche c, int page, int taille) {
        IndexAnnonces.Resultat r = index.rechercher(c, page, taille, false);
        return new Page(r.annonces(), page, taille, r.total(), Conseils.pour(c, r.total()));
    }

    /** Annonce visible du catalogue, sinon vide (inconnue, retirée ou bailleur suspendu). */
    public Optional<AnnonceDocument> lire(String logementId) {
        return index.lire(logementId)
                .filter(d -> "PUBLIEE".equals(d.getStatut()) && !d.isBailleurSuspendu());
    }

    public List<CampusResume> campus() {
        return Arrays.stream(Campus.values()).map(c -> new CampusResume(c, index.compterCampus(c.name()))).toList();
    }

    public Carte carte(CritereRecherche c) {
        CritereRecherche parDistance = new CritereRecherche(c.campus(), c.type(), c.budgetMax(), c.periode(),
                c.distanceMax(), c.disponible(), c.equipements(), fr.logecampus.recherche.domaine.Tri.DISTANCE);
        IndexAnnonces.Resultat r = index.rechercher(parDistance, 0, POINTS_MAX, true);
        return new Carte(r.annonces(), r.total() > POINTS_MAX);
    }
}
