package fr.logecampus.cite.domaine.session;

import fr.logecampus.commun.etat.Etat;

/**
 * Cycle de vie d'une session de candidatures (G01, G02) : fermée (critères publiés, RG-14),
 * ouverte aux candidatures, clôturée (classement en étude), liste validée par le gestionnaire.
 */
public enum EtatSession implements Etat {

    FERMEE {
        @Override
        public EtatSession ouvrir() {
            return OUVERTE;
        }
    },
    OUVERTE {
        @Override
        public EtatSession cloturer() {
            return CLOTUREE;
        }

        @Override
        public void verifierDepotPossible() {
            // Les candidatures ne sont reçues que pendant l'ouverture.
        }
    },
    CLOTUREE {
        @Override
        public EtatSession validerListe() {
            return LISTE_VALIDEE;
        }
    },
    LISTE_VALIDEE {
        @Override
        public void verifierAttributionPossible() {
            // L'attribution suit la validation de la liste (EF-52, EF-53).
        }
    };

    @Override
    public String nom() {
        return name();
    }

    public EtatSession ouvrir() {
        throw interdit("ouvrir la session");
    }

    public EtatSession cloturer() {
        throw interdit("clôturer la session");
    }

    public EtatSession validerListe() {
        throw interdit("valider la liste");
    }

    public void verifierDepotPossible() {
        throw interdit("candidater");
    }

    public void verifierAttributionPossible() {
        throw interdit("attribuer une chambre");
    }
}
