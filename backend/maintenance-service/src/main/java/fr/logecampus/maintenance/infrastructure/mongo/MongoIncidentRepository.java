package fr.logecampus.maintenance.infrastructure.mongo;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import fr.logecampus.maintenance.domaine.BailActif;
import fr.logecampus.maintenance.domaine.EvenementHistorique;
import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.IncidentRepository;
import fr.logecampus.maintenance.domaine.StatutIncident;

/** Adaptateur MongoDB du port {@link IncidentRepository}. */
@Repository
class MongoIncidentRepository implements IncidentRepository {

    private static final Sort PLUS_RECENTS = Sort.by(Sort.Direction.DESC, "dateSignalement");

    private final IncidentMongo mongo;

    MongoIncidentRepository(IncidentMongo mongo) {
        this.mongo = mongo;
    }

    @Override
    public Incident enregistrer(Incident incident) {
        IncidentDocument enregistre = mongo.save(versDocument(incident));
        return versDomaine(enregistre);
    }

    @Override
    public Optional<Incident> parId(String id) {
        return mongo.findById(id).map(this::versDomaine);
    }

    @Override
    public List<Incident> duLocataire(String locataireId) {
        return mongo.findByLocataireId(locataireId, PLUS_RECENTS).stream().map(this::versDomaine).toList();
    }

    @Override
    public List<Incident> duBailleur(String bailleurId, StatutIncident statut) {
        List<IncidentDocument> docs = statut == null
                ? mongo.findByBailleurId(bailleurId, PLUS_RECENTS)
                : mongo.findByBailleurIdAndStatut(bailleurId, statut, PLUS_RECENTS);
        return docs.stream().map(this::versDomaine).toList();
    }

    @Override
    public long nombreOuverts() {
        return mongo.countByStatutNot(StatutIncident.CONFIRME);
    }

    @Override
    public List<Long> delaisTraitementMinutes() {
        return mongo.findByDelaiTraitementMinutesNotNull().stream()
                .map(IncidentDocument::delaiTraitementMinutes)
                .toList();
    }

    private IncidentDocument versDocument(Incident i) {
        return new IncidentDocument(i.id(), i.bailId(), i.logementId(), i.bailleurId(), i.locataireId(),
                i.type(), i.description(), i.photoCle().orElse(null), i.statut(),
                i.reponseBailleur().orElse(null), i.dateIntervention().orElse(null), i.dateSignalement(),
                i.dateResolution().orElse(null), i.dateConfirmation().orElse(null),
                i.delaiTraitement().map(Duration::toMinutes).orElse(null),
                i.historique().stream()
                        .map(h -> new IncidentDocument.Ligne(h.statut(), h.date(), h.commentaire()))
                        .toList());
    }

    private Incident versDomaine(IncidentDocument d) {
        return new Incident(d.id(), new BailActif(d.bailId(), d.logementId(), d.bailleurId()), d.locataireId(),
                d.type(), d.description(), d.photoCle(), d.dateSignalement(), d.statut(), d.reponseBailleur(),
                d.dateIntervention(), d.dateResolution(), d.dateConfirmation(),
                d.historique() == null ? List.of() : d.historique().stream()
                        .map(l -> new EvenementHistorique(l.statut(), l.date(), l.commentaire()))
                        .toList());
    }
}
