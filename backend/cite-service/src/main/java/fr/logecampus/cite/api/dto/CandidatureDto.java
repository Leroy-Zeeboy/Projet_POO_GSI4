package fr.logecampus.cite.api.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Candidature vue par l'étudiant ou le gestionnaire. Le rang est indicatif et non contractuel (RG-14) ;
 * il est vide tant que la candidature n'est pas classée.
 */
public record CandidatureDto(UUID id, UUID sessionId, String matricule, String niveau, boolean inscriptionActive,
        int eloignementKm, String situationSociale, int nombrePieces, String etat, Instant deposeeLe,
        Integer rangIndicatif, Integer nombreCandidats, String chambre, Instant dateLimiteAcceptation,
        Instant accepteeLe, String motifRejet) {
}
