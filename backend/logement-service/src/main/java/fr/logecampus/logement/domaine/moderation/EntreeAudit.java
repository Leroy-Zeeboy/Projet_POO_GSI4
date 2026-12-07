package fr.logecampus.logement.domaine.moderation;

import java.time.Instant;
import java.util.UUID;

/** Ligne du journal d'audit, en insertion seule (EF-60). */
public record EntreeAudit(UUID id, ActionAuditee action, UUID acteurId, UUID cibleId, String motif, Instant survenuLe) {
}
