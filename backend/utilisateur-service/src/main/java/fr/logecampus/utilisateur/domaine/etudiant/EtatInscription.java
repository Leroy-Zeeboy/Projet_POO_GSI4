package fr.logecampus.utilisateur.domaine.etudiant;

import fr.logecampus.commun.etat.Etat;

/**
 * Inscription étudiante (CdC 5) : visiteur, paiement en attente, inscrit ; en cas d'échec, retour à visiteur.
 * Le passage à INSCRIT ne suit que la confirmation signée de l'opérateur (RG-01, RG-09).
 */
public enum EtatInscription implements Etat {

    VISITEUR {
        @Override
        public EtatInscription paiementLance() {
            return PAIEMENT_EN_ATTENTE;
        }

        @Override
        public EtatInscription paiementConfirme() {
            return INSCRIT;
        }
    },
    PAIEMENT_EN_ATTENTE {
        @Override
        public EtatInscription paiementConfirme() {
            return INSCRIT;
        }

        @Override
        public EtatInscription paiementEchoue() {
            return VISITEUR;
        }
    },
    INSCRIT;

    @Override
    public String nom() {
        return name();
    }

    public EtatInscription paiementLance() {
        throw interdit("lancer le paiement d'inscription");
    }

    public EtatInscription paiementConfirme() {
        throw interdit("confirmer l'inscription");
    }

    public EtatInscription paiementEchoue() {
        throw interdit("enregistrer l'échec du paiement");
    }
}
