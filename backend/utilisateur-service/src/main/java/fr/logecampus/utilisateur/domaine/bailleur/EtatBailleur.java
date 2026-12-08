package fr.logecampus.utilisateur.domaine.bailleur;

import fr.logecampus.commun.etat.Etat;

/**
 * Cycle de vie du compte bailleur (EF-06, CdC 5), patron State : chaque état déclare
 * les transitions qu'il permet ; les autres lèvent TransitionInterditeException (HTTP 409).
 */
public enum EtatBailleur implements Etat {

    EN_ATTENTE {
        @Override
        public EtatBailleur valider() {
            return VALIDE;
        }

        @Override
        public EtatBailleur demanderCorrection() {
            return CORRECTION_DEMANDEE;
        }

        @Override
        public EtatBailleur refuser() {
            return REFUSE;
        }

        @Override
        public EtatBailleur suspendre() {
            return SUSPENDU;
        }
    },
    VALIDE {
        @Override
        public EtatBailleur suspendre() {
            return SUSPENDU;
        }

        @Override
        public boolean peutPublier() {
            return true;
        }
    },
    CORRECTION_DEMANDEE {
        @Override
        public EtatBailleur soumettreANouveau() {
            return EN_ATTENTE;
        }

        @Override
        public EtatBailleur suspendre() {
            return SUSPENDU;
        }
    },
    REFUSE,
    SUSPENDU;

    @Override
    public String nom() {
        return name();
    }

    public EtatBailleur valider() {
        throw interdit("valider le compte");
    }

    public EtatBailleur demanderCorrection() {
        throw interdit("demander une correction");
    }

    public EtatBailleur refuser() {
        throw interdit("refuser le compte");
    }

    public EtatBailleur soumettreANouveau() {
        throw interdit("soumettre à nouveau");
    }

    public EtatBailleur suspendre() {
        throw interdit("suspendre le bailleur");
    }

    /** RG-03 : seul un bailleur validé publie. */
    public boolean peutPublier() {
        return false;
    }
}
