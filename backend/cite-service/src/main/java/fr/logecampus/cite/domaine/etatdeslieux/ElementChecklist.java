package fr.logecampus.cite.domaine.etatdeslieux;

import java.util.Objects;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Ligne de la checklist d'un état des lieux. L'état reste vide tant que le gestionnaire
 * ne l'a pas constaté.
 */
public record ElementChecklist(String code, String libelle, EtatElement etat, String commentaire, MontantFcfa retenue) {

    public ElementChecklist {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(libelle, "libelle");
        retenue = retenue == null ? MontantFcfa.ZERO : retenue;
    }

    public static ElementChecklist vierge(String code, String libelle) {
        return new ElementChecklist(code, libelle, null, null, MontantFcfa.ZERO);
    }

    public boolean estRenseigne() {
        return etat != null;
    }

    public ElementConstate constate() {
        return new ElementConstate(code, etat, retenue);
    }
}
