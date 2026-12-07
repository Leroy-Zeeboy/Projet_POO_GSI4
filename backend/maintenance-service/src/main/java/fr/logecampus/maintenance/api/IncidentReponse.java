package fr.logecampus.maintenance.api;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.StatutIncident;
import fr.logecampus.maintenance.domaine.TypeIncident;

/** Incident exposé par l'API (schéma « Incident » de openapi.yaml). Aucune coordonnée (RG-02). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncidentReponse(
        String id,
        String bailId,
        String logementId,
        TypeIncident type,
        String description,
        StatutIncident statut,
        boolean avecPhoto,
        String reponseBailleur,
        Instant dateIntervention,
        Instant dateSignalement,
        Instant dateResolution,
        Instant dateConfirmation,
        Long delaiTraitementMinutes,
        List<HistoriqueReponse> historique) {

    public record HistoriqueReponse(StatutIncident statut, Instant date, String commentaire) {
    }

    static IncidentReponse depuis(Incident i) {
        return new IncidentReponse(i.id(), i.bailId(), i.logementId(), i.type(), i.description(), i.statut(),
                i.photoCle().isPresent(), i.reponseBailleur().orElse(null), i.dateIntervention().orElse(null),
                i.dateSignalement(), i.dateResolution().orElse(null), i.dateConfirmation().orElse(null),
                i.delaiTraitement().map(Duration::toMinutes).orElse(null),
                i.historique().stream()
                        .map(h -> new HistoriqueReponse(h.statut(), h.date(), h.commentaire()))
                        .toList());
    }
}
