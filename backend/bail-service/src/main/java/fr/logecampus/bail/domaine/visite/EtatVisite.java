package fr.logecampus.bail.domaine.visite;

import fr.logecampus.commun.etat.Etat;

/** Demande de visite (EF-25, EF-26) : le bailleur confirme, reporte ou refuse ; un report se confirme ensuite. */
public enum EtatVisite implements Etat {

    EN_ATTENTE {
        @Override
        public EtatVisite confirmer() {
            return CONFIRMEE;
        }

        @Override
        public EtatVisite reporter() {
            return REPORTEE;
        }

        @Override
        public EtatVisite refuser() {
            return REFUSEE;
        }
    },
    REPORTEE {
        @Override
        public EtatVisite confirmer() {
            return CONFIRMEE;
        }

        @Override
        public EtatVisite reporter() {
            return REPORTEE;
        }

        @Override
        public EtatVisite refuser() {
            return REFUSEE;
        }
    },
    CONFIRMEE,
    REFUSEE;

    @Override
    public String nom() {
        return name();
    }

    public EtatVisite confirmer() {
        throw interdit("confirmer la visite");
    }

    public EtatVisite reporter() {
        throw interdit("reporter la visite");
    }

    public EtatVisite refuser() {
        throw interdit("refuser la visite");
    }
}
