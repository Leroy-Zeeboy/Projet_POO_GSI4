package fr.logecampus.logement.domaine.annonce;

import fr.logecampus.commun.etat.Etat;

/**
 * Cycle de vie de l'annonce (EF-14, CdC 5) : publiée, réservée, louée, archivée ; branche suspendue.
 * Patron State : une action non permise lève TransitionInterditeException (HTTP 409).
 */
public enum EtatAnnonce implements Etat {

    PUBLIEE {
        @Override
        public EtatAnnonce modifier() {
            return PUBLIEE;
        }

        @Override
        public EtatAnnonce reserver() {
            return RESERVEE;
        }

        @Override
        public EtatAnnonce louer() {
            return LOUEE;
        }

        @Override
        public EtatAnnonce archiver() {
            return ARCHIVEE;
        }

        @Override
        public EtatAnnonce suspendre() {
            return SUSPENDUE;
        }

        @Override
        public boolean auCatalogue() {
            return true;
        }
    },
    RESERVEE {
        @Override
        public EtatAnnonce louer() {
            return LOUEE;
        }

        @Override
        public EtatAnnonce liberer() {
            return PUBLIEE;
        }
    },
    LOUEE {
        @Override
        public EtatAnnonce liberer() {
            return PUBLIEE;
        }
    },
    ARCHIVEE,
    SUSPENDUE {
        @Override
        public EtatAnnonce retablir() {
            return PUBLIEE;
        }
    };

    @Override
    public String nom() {
        return name();
    }

    public EtatAnnonce modifier() {
        throw interdit("modifier l'annonce");
    }

    public EtatAnnonce reserver() {
        throw interdit("réserver le logement");
    }

    public EtatAnnonce louer() {
        throw interdit("louer le logement");
    }

    public EtatAnnonce liberer() {
        throw interdit("libérer le logement");
    }

    public EtatAnnonce archiver() {
        throw interdit("archiver l'annonce");
    }

    public EtatAnnonce suspendre() {
        throw interdit("suspendre l'annonce");
    }

    public EtatAnnonce retablir() {
        throw interdit("rétablir l'annonce");
    }

    /** Seule une annonce publiée est proposée au catalogue et à la réservation. */
    public boolean auCatalogue() {
        return false;
    }
}
