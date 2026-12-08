package fr.logecampus.bail.domaine.reservation;

import fr.logecampus.commun.etat.Etat;

/**
 * Réservation par caution (EF-30, RG-05 à RG-07), patron State. Elle n'est confirmée que sur
 * paiement.confirme ; une réservation confirmée expire si le bail n'est pas signé à temps (RG-06).
 */
public enum EtatReservation implements Etat {

    EN_ATTENTE_PAIEMENT {
        @Override
        public EtatReservation confirmer() {
            return CONFIRMEE;
        }

        @Override
        public EtatReservation annuler() {
            return ANNULEE;
        }
    },
    CONFIRMEE {
        @Override
        public EtatReservation expirer() {
            return EXPIREE;
        }

        @Override
        public EtatReservation annuler() {
            return ANNULEE;
        }

        @Override
        public EtatReservation convertirEnBail() {
            return CONVERTIE_EN_BAIL;
        }
    },
    ANNULEE,
    EXPIREE,
    CONVERTIE_EN_BAIL;

    @Override
    public String nom() {
        return name();
    }

    public EtatReservation confirmer() {
        throw interdit("confirmer la réservation");
    }

    public EtatReservation annuler() {
        throw interdit("annuler la réservation");
    }

    public EtatReservation expirer() {
        throw interdit("faire expirer la réservation");
    }

    public EtatReservation convertirEnBail() {
        throw interdit("convertir la réservation en bail");
    }
}
