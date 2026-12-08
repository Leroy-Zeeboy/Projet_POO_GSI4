package fr.logecampus.maintenance.domaine.etat;

import fr.logecampus.commun.etat.Etat;
import fr.logecampus.maintenance.domaine.StatutIncident;

/**
 * Patron State de l'incident (RG-13) : RECU → PLANIFIE → RESOLU → CONFIRME,
 * avec RESOLU → ROUVERT → PLANIFIE en cas de réouverture (EF-48).
 * Chaque état n'autorise que ses transitions ; les autres lèvent TransitionInterditeException.
 */
public interface EtatIncident extends Etat {

    StatutIncident statut();

    @Override
    default String nom() {
        return statut().name();
    }

    default EtatIncident planifier() {
        throw interdit("planifier l'intervention");
    }

    default EtatIncident resoudre() {
        throw interdit("marquer résolu");
    }

    default EtatIncident confirmer() {
        throw interdit("confirmer la résolution");
    }

    default EtatIncident rouvrir() {
        throw interdit("rouvrir");
    }

    /** Vrai tant que la résolution n'est pas confirmée par le locataire. */
    default boolean ouvert() {
        return true;
    }

    static EtatIncident depuis(StatutIncident statut) {
        return switch (statut) {
            case RECU -> new Recu();
            case PLANIFIE -> new Planifie();
            case RESOLU -> new Resolu();
            case CONFIRME -> new Confirme();
            case ROUVERT -> new Rouvert();
        };
    }
}
