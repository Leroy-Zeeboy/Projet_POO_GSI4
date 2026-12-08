package fr.logecampus.logement.domaine.moderation;

import java.time.Instant;
import java.util.UUID;

/** Signalement d'une annonce non conforme après visite (EF-32). */
public record Signalement(UUID id, UUID logementId, UUID etudiantId, String motif, StatutSignalement statut,
        Instant creeLe, Instant traiteLe) {
}
