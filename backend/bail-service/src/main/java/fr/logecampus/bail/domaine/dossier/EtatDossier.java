package fr.logecampus.bail.domaine.dossier;

import fr.logecampus.commun.etat.Etat;

/** Dossier de location (EF-28, EF-29, CdC 5) : déposé, pièces demandées, accepté ou refusé, bail préparé. */
public enum EtatDossier implements Etat {

    DEPOSE(2) {
        @Override
        public EtatDossier accepter() {
            return ACCEPTE;
        }

        @Override
        public EtatDossier refuser() {
            return REFUSE;
        }

        @Override
        public EtatDossier demanderPieces() {
            return PIECES_DEMANDEES;
        }
    },
    PIECES_DEMANDEES(2) {
        @Override
        public EtatDossier accepter() {
            return ACCEPTE;
        }

        @Override
        public EtatDossier refuser() {
            return REFUSE;
        }
    },
    ACCEPTE(3) {
        @Override
        public EtatDossier preparerBail() {
            return BAIL_PREPARE;
        }
    },
    REFUSE(2),
    BAIL_PREPARE(3);

    private final int etape;

    EtatDossier(int etape) {
        this.etape = etape;
    }

    @Override
    public String nom() {
        return name();
    }

    /** E09 : 1 visite et dossier, 2 validation du bailleur, 3 bail-caution-état des lieux. */
    public int etape() {
        return etape;
    }

    public EtatDossier accepter() {
        throw interdit("accepter le dossier");
    }

    public EtatDossier refuser() {
        throw interdit("refuser le dossier");
    }

    public EtatDossier demanderPieces() {
        throw interdit("demander des pièces");
    }

    public EtatDossier preparerBail() {
        throw interdit("préparer le bail");
    }
}
