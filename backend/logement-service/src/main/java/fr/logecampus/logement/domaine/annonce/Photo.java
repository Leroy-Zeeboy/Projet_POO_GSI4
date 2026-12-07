package fr.logecampus.logement.domaine.annonce;

import java.time.Instant;
import java.util.UUID;

/** Photo d'une annonce (EF-13) ; vignette et taille moyenne produites en tâche de fond. */
public record Photo(UUID id, UUID logementId, int ordre, String cleOriginale, String cleVignette, String cleMoyenne,
        String typeMime, long tailleOctets, Instant deposeeLe) {
}
