package fr.logecampus.bail.domaine.bail;

import fr.logecampus.commun.etat.Etat;

/**
 * Bail (EF-33, EF-34, EF-43, CdC 5) : brouillon, en attente de signatures, signé, actif, terminé ;
 * branches en retard et résilié. RG-08 : actif seulement après double signature et caution payée.
 */
public enum EtatBail implements Etat {

    BROUILLON {
        @Override
        public EtatBail envoyerEnSignature() {
            return EN_ATTENTE_SIGNATURES;
        }
    },
    EN_ATTENTE_SIGNATURES {
        @Override
        public EtatBail signer() {
            return EN_ATTENTE_SIGNATURES;
        }

        @Override
        public EtatBail signaturesCompletes() {
            return SIGNE;
        }
    },
    SIGNE {
        @Override
        public EtatBail activer() {
            return ACTIF;
        }

        @Override
        public boolean etatDesLieuxEntreePossible() {
            return true;
        }
    },
    ACTIF {
        @Override
        public EtatBail passerEnRetard() {
            return EN_RETARD;
        }

        @Override
        public EtatBail demanderResiliation() {
            return ACTIF;
        }

        @Override
        public EtatBail terminer() {
            return TERMINE;
        }

        @Override
        public EtatBail resilier() {
            return RESILIE;
        }

        @Override
        public boolean etatDesLieuxEntreePossible() {
            return true;
        }

        @Override
        public boolean etatDesLieuxSortiePossible() {
            return true;
        }

        @Override
        public boolean enCours() {
            return true;
        }
    },
    EN_RETARD {
        @Override
        public EtatBail passerEnRetard() {
            return EN_RETARD;
        }

        @Override
        public EtatBail regulariser() {
            return ACTIF;
        }

        @Override
        public EtatBail demanderResiliation() {
            return EN_RETARD;
        }

        @Override
        public EtatBail terminer() {
            return TERMINE;
        }

        @Override
        public EtatBail resilier() {
            return RESILIE;
        }

        @Override
        public boolean etatDesLieuxEntreePossible() {
            return true;
        }

        @Override
        public boolean etatDesLieuxSortiePossible() {
            return true;
        }

        @Override
        public boolean enCours() {
            return true;
        }
    },
    TERMINE,
    RESILIE;

    @Override
    public String nom() {
        return name();
    }

    public EtatBail envoyerEnSignature() {
        throw interdit("envoyer le bail en signature");
    }

    public EtatBail signer() {
        throw interdit("signer le bail");
    }

    public EtatBail signaturesCompletes() {
        throw interdit("clore les signatures");
    }

    public EtatBail activer() {
        throw interdit("activer le bail");
    }

    public EtatBail passerEnRetard() {
        throw interdit("passer le bail en retard");
    }

    public EtatBail regulariser() {
        throw interdit("régulariser le bail");
    }

    public EtatBail demanderResiliation() {
        throw interdit("demander la résiliation");
    }

    public EtatBail terminer() {
        throw interdit("terminer le bail");
    }

    public EtatBail resilier() {
        throw interdit("résilier le bail");
    }

    public boolean etatDesLieuxEntreePossible() {
        return false;
    }

    public boolean etatDesLieuxSortiePossible() {
        return false;
    }

    /** Bail actif ou en retard : le locataire occupe le logement (RG-13). */
    public boolean enCours() {
        return false;
    }
}
