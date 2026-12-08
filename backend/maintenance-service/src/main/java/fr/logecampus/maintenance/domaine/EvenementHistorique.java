package fr.logecampus.maintenance.domaine;

import java.time.Instant;
import java.util.Objects;

/** Ligne du suivi d'un incident : nouveau statut, moment (UTC) et commentaire éventuel. */
public record EvenementHistorique(StatutIncident statut, Instant date, String commentaire) {

    public EvenementHistorique {
        Objects.requireNonNull(statut, "statut");
        Objects.requireNonNull(date, "date");
    }
}
