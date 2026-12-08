package fr.logecampus.cite.api.dto;

import java.time.Instant;

/** RG-14 : critères publiés avant l'ouverture (pondérations et barème de l'éloignement). */
public record CriteresDto(int poidsInscriptionActive, int poidsEloignement, int poidsSituationSociale,
        int plafondEloignementKm, Instant publiesLe) {
}
