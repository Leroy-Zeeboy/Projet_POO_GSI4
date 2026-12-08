package fr.logecampus.maintenance.domaine.etat;

import fr.logecampus.maintenance.domaine.StatutIncident;

/** Résolu selon le bailleur ; le locataire confirme ou rouvre (EF-46, EF-48). */
public record Resolu() implements EtatIncident {

    @Override
    public StatutIncident statut() {
        return StatutIncident.RESOLU;
    }

    @Override
    public EtatIncident confirmer() {
        return new Confirme();
    }

    @Override
    public EtatIncident rouvrir() {
        return new Rouvert();
    }
}
