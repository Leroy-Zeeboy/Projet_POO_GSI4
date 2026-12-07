package fr.logecampus.cite.domaine.etatdeslieux;

import java.util.Objects;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Élément de la checklist tel que constaté.
 *
 * @param retenue montant proposé par le gestionnaire pour une dégradation (sortie seulement)
 */
public record ElementConstate(String code, EtatElement etat, MontantFcfa retenue) {

    public ElementConstate {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(etat, "etat");
        retenue = retenue == null ? MontantFcfa.ZERO : retenue;
    }
}
