package fr.logecampus.maintenance.domaine.etat;

import fr.logecampus.maintenance.domaine.StatutIncident;

/** Incident reçu, en attente de la réponse du bailleur. */
public record Recu() implements EtatIncident {

    @Override
    public StatutIncident statut() {
        return StatutIncident.RECU;
    }

    @Override
    public EtatIncident planifier() {
        return new Planifie();
    }
}
