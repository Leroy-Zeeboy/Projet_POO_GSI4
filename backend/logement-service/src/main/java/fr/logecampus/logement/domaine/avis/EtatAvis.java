package fr.logecampus.logement.domaine.avis;

import fr.logecampus.commun.etat.Etat;

/**
 * Cycle de vie d'un avis (EF-08, EF-58) : visible, signalé, puis conservé (visible) ou masqué.
 * Patron State : une action non permise lève TransitionInterditeException (HTTP 409).
 */
public enum EtatAvis implements Etat {

    VISIBLE {
        @Override
        public EtatAvis signaler() {
            return SIGNALE;
        }

        @Override
        public boolean affiche() {
            return true;
        }
    },
    SIGNALE {
        @Override
        public EtatAvis signaler() {
            return SIGNALE;
        }

        @Override
        public EtatAvis masquer() {
            return MASQUE;
        }

        @Override
        public EtatAvis conserver() {
            return VISIBLE;
        }

        /** Reste affiché tant que l'administrateur n'a pas tranché. */
        @Override
        public boolean affiche() {
            return true;
        }
    },
    MASQUE;

    public EtatAvis signaler() {
        throw interdit("signaler");
    }

    public EtatAvis masquer() {
        throw interdit("masquer");
    }

    public EtatAvis conserver() {
        throw interdit("conserver");
    }

    public boolean affiche() {
        return false;
    }

    @Override
    public String nom() {
        return name();
    }
}
