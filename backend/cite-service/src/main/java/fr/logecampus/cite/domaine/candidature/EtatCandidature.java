package fr.logecampus.cite.domaine.candidature;

import fr.logecampus.commun.etat.Etat;

/**
 * Cycle de vie d'une candidature en cité (cahier des charges, section 5) :
 * à compléter, déposée, en étude, attribuée ; branches : rejetée, en liste d'attente, désistée.
 * Chaque état n'autorise que ses transitions ; les autres lèvent TransitionInterditeException.
 */
public enum EtatCandidature implements Etat {

    A_COMPLETER {
        @Override
        public EtatCandidature ajouterPiece() {
            return this;
        }

        @Override
        public EtatCandidature deposer() {
            return DEPOSEE;
        }

        @Override
        public EtatCandidature desister() {
            return DESISTEE;
        }
    },
    DEPOSEE {
        @Override
        public EtatCandidature mettreEnEtude() {
            return EN_ETUDE;
        }

        @Override
        public EtatCandidature rejeter() {
            return REJETEE;
        }

        @Override
        public EtatCandidature desister() {
            return DESISTEE;
        }
    },
    EN_ETUDE {
        @Override
        public EtatCandidature classer(boolean retenue) {
            return retenue ? EN_ETUDE : LISTE_ATTENTE;
        }

        @Override
        public EtatCandidature rejeter() {
            return REJETEE;
        }

        @Override
        public EtatCandidature attribuer() {
            return ATTRIBUEE;
        }

        @Override
        public EtatCandidature desister() {
            return DESISTEE;
        }
    },
    LISTE_ATTENTE {
        @Override
        public EtatCandidature rejeter() {
            return REJETEE;
        }

        @Override
        public EtatCandidature attribuer() {
            return ATTRIBUEE;
        }

        @Override
        public EtatCandidature desister() {
            return DESISTEE;
        }
    },
    ATTRIBUEE {
        @Override
        public EtatCandidature accepter() {
            return ATTRIBUEE;
        }

        @Override
        public EtatCandidature desister() {
            return DESISTEE;
        }

        @Override
        public EtatCandidature expirer() {
            return DESISTEE;
        }
    },
    REJETEE,
    DESISTEE;

    @Override
    public String nom() {
        return name();
    }

    public EtatCandidature ajouterPiece() {
        throw interdit("ajouter une pièce");
    }

    public EtatCandidature deposer() {
        throw interdit("déposer");
    }

    public EtatCandidature mettreEnEtude() {
        throw interdit("mettre en étude");
    }

    public EtatCandidature classer(boolean retenue) {
        throw interdit("classer");
    }

    public EtatCandidature rejeter() {
        throw interdit("rejeter");
    }

    public EtatCandidature attribuer() {
        throw interdit("attribuer une chambre");
    }

    public EtatCandidature accepter() {
        throw interdit("accepter la chambre");
    }

    public EtatCandidature desister() {
        throw interdit("se désister");
    }

    public EtatCandidature expirer() {
        throw interdit("expirer");
    }
}
