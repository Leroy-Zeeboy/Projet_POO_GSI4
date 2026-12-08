package fr.logecampus.cite.application;

import java.time.Instant;
import java.util.UUID;

/** Fait métier publié après validation de la transaction sur le topic candidature.attribuee (EF-53). */
public record CandidatureAttribuee(UUID candidatureId, String etudiantId, String chambre, Instant dateLimiteAcceptation) {
}
