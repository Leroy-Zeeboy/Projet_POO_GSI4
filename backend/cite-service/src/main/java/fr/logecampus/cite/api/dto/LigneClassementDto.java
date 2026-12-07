package fr.logecampus.cite.api.dto;

import java.time.Instant;
import java.util.UUID;

/** G02 : ligne du classement ; « retenue » = dans le nombre de chambres disponibles. */
public record LigneClassementDto(int rang, int score, boolean retenue, UUID candidatureId, String matricule,
        String niveau, boolean inscriptionActive, int eloignementKm, String situationSociale, String etat,
        String chambre, Instant dateLimiteAcceptation, Instant accepteeLe) {
}
