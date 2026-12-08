package fr.logecampus.maintenance.domaine.etat;

import fr.logecampus.maintenance.domaine.StatutIncident;

/** Résolution confirmée par le locataire : l'incident est clos (RG-13). */
public record Confirme() implements EtatIncident {

    @Override
    public StatutIncident statut() {
        return StatutIncident.CONFIRME;
    }

    @Override
    public boolean ouvert() {
        return false;
    }
}
