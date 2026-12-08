package fr.logecampus.maintenance.infrastructure.mongo;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import fr.logecampus.maintenance.domaine.StatutIncident;

interface IncidentMongo extends MongoRepository<IncidentDocument, String> {

    List<IncidentDocument> findByLocataireId(String locataireId, Sort tri);

    List<IncidentDocument> findByBailleurId(String bailleurId, Sort tri);

    List<IncidentDocument> findByBailleurIdAndStatut(String bailleurId, StatutIncident statut, Sort tri);

    long countByStatutNot(StatutIncident statut);

    List<IncidentDocument> findByDelaiTraitementMinutesNotNull();
}
