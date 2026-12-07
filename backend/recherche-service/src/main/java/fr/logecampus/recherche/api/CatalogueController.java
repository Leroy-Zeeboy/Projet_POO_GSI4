package fr.logecampus.recherche.api;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.recherche.api.Dtos.CartePublique;
import fr.logecampus.recherche.api.Dtos.CarteInscrit;
import fr.logecampus.recherche.api.Dtos.PageCartes;
import fr.logecampus.recherche.api.Dtos.PointCarte;
import fr.logecampus.recherche.api.Dtos.Position;
import fr.logecampus.recherche.application.ServiceCatalogue;
import fr.logecampus.recherche.domaine.CritereRecherche;
import fr.logecampus.recherche.domaine.Periode;
import fr.logecampus.recherche.domaine.Tri;
import fr.logecampus.recherche.infrastructure.AnnonceDocument;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Catalogue public (E01) et recherche des inscrits. Lecture seule. */
@RestController
@Validated
public class CatalogueController {

    private static final Set<String> TYPES = Set.of("CHAMBRE", "STUDIO", "APPARTEMENT", "MINI_CITE");
    private static final Set<String> EQUIPEMENTS = Set.of("EAU_INCLUSE", "EAU_COURANTE", "FORAGE",
            "ELECTRICITE_PREPAYEE", "COMPTEUR_INDIVIDUEL", "DOUCHE_INTERNE", "ESPACE_CUISINE", "GARDIEN",
            "SECURITE_24H", "PARKING");
    private static final CacheControl CACHE_PUBLIC = CacheControl.maxAge(Duration.ofSeconds(60)).cachePublic();

    private final ServiceCatalogue service;

    public CatalogueController(ServiceCatalogue service) {
        this.service = service;
    }

    /** Aucun filtre par équipement pour un visiteur : il permettrait de déduire une donnée verrouillée (EF-01). */
    @GetMapping("/api/catalogue/logements")
    @PreAuthorize("permitAll()")
    public ResponseEntity<PageCartes<CartePublique>> catalogue(
            @RequestParam(required = false) String campus, @RequestParam(required = false) String type,
            @RequestParam(required = false) @Min(0) Long budgetMax, @RequestParam(required = false) Periode periode,
            @RequestParam(required = false) @Min(0) Integer distanceMax,
            @RequestParam(required = false) Boolean disponible, @RequestParam(required = false) Tri tri,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        CritereRecherche c = critere(campus, type, budgetMax, periode, distanceMax, disponible, Set.of(), tri);
        ServiceCatalogue.Page p = service.rechercher(c, page, taille);
        return ResponseEntity.ok().cacheControl(CACHE_PUBLIC).body(new PageCartes<>(
                p.annonces().stream().map(CatalogueController::publique).toList(), p.page(), p.taille(), p.total(),
                p.conseils().stream().map(Enum::name).toList()));
    }

    @GetMapping("/api/catalogue/logements/{logementId}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<CartePublique> carte(@PathVariable String logementId) {
        return service.lire(logementId)
                .map(d -> ResponseEntity.ok().cacheControl(CACHE_PUBLIC).body(publique(d)))
                .orElseThrow(() -> new LogementAbsentException(logementId));
    }

    @GetMapping("/api/catalogue/campus")
    @PreAuthorize("permitAll()")
    public List<Dtos.CampusResume> campus() {
        return service.campus().stream()
                .map(c -> new Dtos.CampusResume(c.campus().name(), c.campus().libelle(), c.nombreAnnonces()))
                .toList();
    }

    @GetMapping("/api/catalogue/inscrits/logements")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    public PageCartes<CarteInscrit> inscrits(
            @RequestParam(required = false) String campus, @RequestParam(required = false) String type,
            @RequestParam(required = false) @Min(0) Long budgetMax, @RequestParam(required = false) Periode periode,
            @RequestParam(required = false) @Min(0) Integer distanceMax,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) Set<String> equipements, @RequestParam(required = false) Tri tri,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int taille) {
        CritereRecherche c = critere(campus, type, budgetMax, periode, distanceMax, disponible, equipements, tri);
        ServiceCatalogue.Page p = service.rechercher(c, page, taille);
        return new PageCartes<>(p.annonces().stream().map(CatalogueController::inscrit).toList(), p.page(), p.taille(),
                p.total(), p.conseils().stream().map(Enum::name).toList());
    }

    @GetMapping("/api/catalogue/inscrits/carte")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    public Dtos.Carte carteOsm(
            @RequestParam(required = false) String campus, @RequestParam(required = false) String type,
            @RequestParam(required = false) @Min(0) Long budgetMax, @RequestParam(required = false) Periode periode,
            @RequestParam(required = false) @Min(0) Integer distanceMax,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) Set<String> equipements) {
        ServiceCatalogue.Carte carte = service.carte(
                critere(campus, type, budgetMax, periode, distanceMax, disponible, equipements, null));
        return new Dtos.Carte(carte.points().stream()
                .map(d -> new PointCarte(d.getLogementId(), d.getTitre(), d.getLoyerMensuelFcfa(), position(d)))
                .toList(), carte.tronque());
    }

    private static CritereRecherche critere(String campus, String type, Long budgetMax, Periode periode,
            Integer distanceMax, Boolean disponible, Set<String> equipements, Tri tri) {
        if (type != null && !TYPES.contains(type)) {
            throw new IllegalArgumentException("Type de logement inconnu : " + type);
        }
        if (equipements != null && !EQUIPEMENTS.containsAll(equipements)) {
            throw new IllegalArgumentException("Équipement inconnu.");
        }
        return new CritereRecherche(campus, type, budgetMax, periode, distanceMax, disponible, equipements, tri);
    }

    static CartePublique publique(AnnonceDocument d) {
        return new CartePublique(d.getLogementId(), d.getTitre(), d.getType(), d.getCampus(), d.getDistanceMinutes(),
                d.getLoyerMensuelFcfa(), annuel(d), d.isVerifie(), d.isVisiteDisponible(), d.getPlacesRestantes());
    }

    static CarteInscrit inscrit(AnnonceDocument d) {
        return new CarteInscrit(d.getLogementId(), d.getTitre(), d.getType(), d.getCampus(), d.getDistanceMinutes(),
                d.getLoyerMensuelFcfa(), annuel(d), d.isVerifie(), d.isVisiteDisponible(), d.getPlacesRestantes(),
                d.getEquipements(), position(d));
    }

    /** EF-18 : loyer annuel = loyer mensuel × 12. */
    private static long annuel(AnnonceDocument d) {
        return MontantFcfa.de(d.getLoyerMensuelFcfa()).annuel().valeur();
    }

    private static Position position(AnnonceDocument d) {
        return d.getPosition() == null ? null : new Position(d.getPosition().getLat(), d.getPosition().getLon());
    }
}
