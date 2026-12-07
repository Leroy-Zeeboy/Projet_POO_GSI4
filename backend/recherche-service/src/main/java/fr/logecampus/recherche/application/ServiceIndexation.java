package fr.logecampus.recherche.application;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.recherche.infrastructure.AnnonceDocument;
import fr.logecampus.recherche.infrastructure.IndexAnnonces;

/**
 * Modèle de lecture : l'index se construit et se reconstruit en rejouant les événements (aucune donnée métier modifiée).
 * Un eventId déjà traité est ignoré.
 */
@Service
public class ServiceIndexation {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceIndexation.class);

    private final IndexAnnonces index;

    public ServiceIndexation(IndexAnnonces index) {
        this.index = index;
    }

    public void recevoir(JsonNode enveloppe) {
        String eventId = enveloppe.path("eventId").asText();
        String type = enveloppe.path("type").asText();
        JsonNode p = enveloppe.path("payload");
        if (eventId.isBlank() || !index.marquerEvenement(eventId)) {
            return;
        }
        switch (type) {
            case Topics.ANNONCE_PUBLIEE -> indexer(p, true);
            case Topics.ANNONCE_MODIFIEE -> indexer(p, false);
            case Topics.ANNONCE_STATUT_CHANGE -> changerStatut(p);
            case Topics.BAILLEUR_SUSPENDU -> suspendre(p.path("bailleurId").asText());
            default -> LOG.warn("Événement {} ignoré par recherche-service", type);
        }
    }

    private void indexer(JsonNode p, boolean publication) {
        String id = p.path("logementId").asText();
        AnnonceDocument doc = index.lire(id).orElseGet(AnnonceDocument::new);
        doc.setLogementId(id);
        doc.setBailleurId(p.path("bailleurId").asText());
        doc.setTitre(p.path("titre").asText());
        doc.setType(p.path("type").asText());
        doc.setCampus(p.path("campus").asText());
        doc.setDistanceMinutes(p.path("distanceMinutes").asInt());
        doc.setLoyerMensuelFcfa(p.path("loyerMensuelFcfa").asLong());
        doc.setVerifie(p.path("verifie").asBoolean());
        doc.setPlacesRestantes(p.path("placesRestantes").asInt());
        doc.setVisiteDisponible(p.path("visiteDisponible").asBoolean(false));
        List<String> equipements = new ArrayList<>();
        p.path("equipements").forEach(e -> equipements.add(e.asText()));
        doc.setEquipements(equipements);
        doc.setPosition(p.hasNonNull("latitude") && p.hasNonNull("longitude")
                ? new GeoPoint(p.path("latitude").asDouble(), p.path("longitude").asDouble()) : null);
        if (publication || doc.getStatut() == null) {
            doc.setStatut("PUBLIEE");
        }
        doc.setBailleurSuspendu(index.bailleurSuspendu(doc.getBailleurId()));
        index.enregistrer(doc);
    }

    private void changerStatut(JsonNode p) {
        String id = p.path("logementId").asText();
        index.lire(id).ifPresentOrElse(doc -> {
            doc.setStatut(p.path("statut").asText());
            index.enregistrer(doc);
        }, () -> LOG.warn("Statut reçu pour une annonce inconnue {}", id));
    }

    private void suspendre(String bailleurId) {
        index.marquerBailleurSuspendu(bailleurId);
        for (AnnonceDocument doc : index.annoncesDuBailleur(bailleurId)) {
            doc.setBailleurSuspendu(true);
            index.enregistrer(doc);
        }
    }
}
