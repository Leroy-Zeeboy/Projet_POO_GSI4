package fr.logecampus.maintenance.domaine.etat;

import fr.logecampus.maintenance.domaine.StatutIncident;

/** Intervention planifiée par le bailleur. */
public record Planifie() implements EtatIncident {

    @Override
    public StatutIncident statut() {
        return StatutIncident.PLANIFIE;
    }

    @Override
    public EtatIncident resoudre() {
        return new Resolu();
    }
}
