package fr.logecampus.maintenance.domaine.etat;

import fr.logecampus.maintenance.domaine.StatutIncident;

/** Rouvert par le locataire (EF-48) : le bailleur doit replanifier, l'ordre de RG-13 reprend. */
public record Rouvert() implements EtatIncident {

    @Override
    public StatutIncident statut() {
        return StatutIncident.ROUVERT;
    }

    @Override
    public EtatIncident planifier() {
        return new Planifie();
    }
}
