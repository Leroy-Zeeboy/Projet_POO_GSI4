package fr.logecampus.maintenance.infrastructure.mongo;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import fr.logecampus.maintenance.domaine.StatutIncident;
import fr.logecampus.maintenance.domaine.TypeIncident;

/** Représentation MongoDB d'un incident (collection « incidents »). */
@Document("incidents")
record IncidentDocument(
        @Id String id,
        String bailId,
        String logementId,
        @Indexed String bailleurId,
        @Indexed String locataireId,
        TypeIncident type,
        String description,
        String photoCle,
        @Indexed StatutIncident statut,
        String reponseBailleur,
        Instant dateIntervention,
        Instant dateSignalement,
        Instant dateResolution,
        Instant dateConfirmation,
        Long delaiTraitementMinutes,
        List<Ligne> historique) {

    record Ligne(StatutIncident statut, Instant date, String commentaire) {
    }
}
