package fr.logecampus.cite.domaine.etatdeslieux;

import fr.logecampus.commun.etat.Etat;

/** G03 : un état des lieux est à faire, puis signé ; une fois signé, il ne change plus. */
public enum StatutEtatDesLieux implements Etat {

    A_FAIRE {
        @Override
        public StatutEtatDesLieux modifier() {
            return this;
        }

        @Override
        public StatutEtatDesLieux signer() {
            return SIGNE;
        }
    },
    SIGNE;

    @Override
    public String nom() {
        return name();
    }

    public StatutEtatDesLieux modifier() {
        throw interdit("modifier l'état des lieux");
    }

    public StatutEtatDesLieux signer() {
        throw interdit("signer l'état des lieux");
    }
}
