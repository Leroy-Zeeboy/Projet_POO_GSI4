package fr.logecampus.recherche.infrastructure;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Repository;

import fr.logecampus.recherche.domaine.CritereRecherche;
import jakarta.annotation.PostConstruct;

/** Accès à l'index Elasticsearch des annonces. */
@Repository
public class IndexAnnonces {

    private static final String EVENEMENT = "EVENEMENT";
    private static final String SUSPENSION = "BAILLEUR_SUSPENDU";

    public record Resultat(List<AnnonceDocument> annonces, long total) {
    }

    private final ElasticsearchOperations es;

    public IndexAnnonces(ElasticsearchOperations es) {
        this.es = es;
    }

    /** Crée les index et leur mapping (geo_point pour la position) s'ils n'existent pas encore. */
    @PostConstruct
    public void creerIndex() {
        for (Class<?> type : List.of(AnnonceDocument.class, MarqueurDocument.class)) {
            IndexOperations ops = es.indexOps(type);
            if (!ops.exists()) {
                ops.createWithMapping();
            }
        }
    }

    public Optional<AnnonceDocument> lire(String logementId) {
        return Optional.ofNullable(es.get(logementId, AnnonceDocument.class));
    }

    public void enregistrer(AnnonceDocument doc) {
        es.save(doc);
    }

    /** Vrai si l'événement est nouveau ; il est alors marqué comme traité. */
    public boolean marquerEvenement(String eventId) {
        String id = "evt-" + eventId;
        if (es.exists(id, MarqueurDocument.class)) {
            return false;
        }
        es.save(new MarqueurDocument(id, EVENEMENT, Instant.now()));
        return true;
    }

    public void marquerBailleurSuspendu(String bailleurId) {
        es.save(new MarqueurDocument("suspendu-" + bailleurId, SUSPENSION, Instant.now()));
    }

    public boolean bailleurSuspendu(String bailleurId) {
        return es.exists("suspendu-" + bailleurId, MarqueurDocument.class);
    }

    /** Rafraîchit d'abord l'index : une annonce indexée à l'instant doit aussi être retirée (RG-16). */
    public List<AnnonceDocument> annoncesDuBailleur(String bailleurId) {
        es.indexOps(AnnonceDocument.class).refresh();
        Query q = new CriteriaQuery(new Criteria("bailleurId").is(bailleurId)).setPageable(PageRequest.of(0, 1000));
        return es.search(q, AnnonceDocument.class).stream().map(SearchHit::getContent).toList();
    }

    public Resultat rechercher(CritereRecherche c, int page, int taille, boolean avecPositionSeulement) {
        CriteriaQuery q = new CriteriaQuery(criteres(c, avecPositionSeulement));
        q.setPageable(PageRequest.of(page, taille, tri(c)));
        q.setTrackTotalHits(true);
        SearchHits<AnnonceDocument> hits = es.search(q, AnnonceDocument.class);
        return new Resultat(hits.stream().map(SearchHit::getContent).toList(), hits.getTotalHits());
    }

    public long compterCampus(String campus) {
        return es.count(new CriteriaQuery(visibles().and(new Criteria("campus").is(campus))), AnnonceDocument.class);
    }

    public void rafraichir() {
        es.indexOps(IndexCoordinates.of("annonces")).refresh();
        es.indexOps(IndexCoordinates.of("marqueurs")).refresh();
    }

    /** RG-16 et cycle de vie : seules les annonces publiées d'un bailleur non suspendu sont visibles. */
    private static Criteria visibles() {
        return new Criteria("statut").is("PUBLIEE").and(new Criteria("bailleurSuspendu").is(false));
    }

    private static Criteria criteres(CritereRecherche c, boolean avecPosition) {
        Criteria cr = visibles();
        if (c.campus() != null) {
            cr = cr.and(new Criteria("campus").is(c.campus()));
        }
        if (c.type() != null) {
            cr = cr.and(new Criteria("type").is(c.type()));
        }
        if (c.loyerMensuelMax() != null) {
            cr = cr.and(new Criteria("loyerMensuelFcfa").lessThanEqual(c.loyerMensuelMax()));
        }
        if (c.distanceMax() != null) {
            cr = cr.and(new Criteria("distanceMinutes").lessThanEqual(c.distanceMax()));
        }
        if (Boolean.TRUE.equals(c.disponible())) {
            cr = cr.and(new Criteria("placesRestantes").greaterThanEqual(1));
        }
        for (String equipement : c.equipements()) {
            cr = cr.and(new Criteria("equipements").is(equipement));
        }
        if (avecPosition) {
            cr = cr.and(new Criteria("position").exists());
        }
        return cr;
    }

    private static Sort tri(CritereRecherche c) {
        return switch (c.tri()) {
            case PRIX_CROISSANT -> Sort.by(Sort.Order.asc("loyerMensuelFcfa"), Sort.Order.asc("distanceMinutes"));
            case PRIX_DECROISSANT -> Sort.by(Sort.Order.desc("loyerMensuelFcfa"), Sort.Order.asc("distanceMinutes"));
            case DISTANCE -> Sort.by(Sort.Order.asc("distanceMinutes"), Sort.Order.asc("loyerMensuelFcfa"));
            case PERTINENCE -> Sort.by(Sort.Order.desc("verifie"), Sort.Order.asc("distanceMinutes"),
                    Sort.Order.asc("loyerMensuelFcfa"));
        };
    }
}
