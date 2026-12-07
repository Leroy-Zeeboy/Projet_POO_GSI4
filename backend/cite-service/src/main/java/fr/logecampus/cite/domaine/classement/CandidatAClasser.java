package fr.logecampus.cite.domaine.classement;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Données d'une candidature utiles au classement, et elles seules. */
public record CandidatAClasser(
        UUID candidatureId, Instant deposeeLe, boolean inscriptionActive, int eloignementKm,
        SituationSociale situationSociale) {

    public CandidatAClasser {
        Objects.requireNonNull(candidatureId, "candidatureId");
        Objects.requireNonNull(deposeeLe, "deposeeLe");
        Objects.requireNonNull(situationSociale, "situationSociale");
        if (eloignementKm < 0) {
            throw new IllegalArgumentException("L'éloignement ne peut pas être négatif.");
        }
    }
}
