package fr.logecampus.maintenance.api;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Indicateurs du tableau de bord A04 (EF-59). */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record IndicateursReponse(long incidentsOuverts, Long delaiMoyenResolutionMinutes) {
}
