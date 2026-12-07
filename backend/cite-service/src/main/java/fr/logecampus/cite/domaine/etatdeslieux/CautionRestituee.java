package fr.logecampus.cite.domaine.etatdeslieux;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * EF-54 : caution restituée calculée à partir des états des lieux d'entrée et de sortie.
 * Seule une dégradation constatée à la sortie sur un élément non dégradé à l'entrée est retenue ;
 * l'usure normale ne l'est jamais. La restitution ne descend pas sous zéro.
 */
public final class CautionRestituee {

    private CautionRestituee() {
    }

    public static MontantFcfa calculer(MontantFcfa caution, List<ElementConstate> entree, List<ElementConstate> sortie) {
        Map<String, ElementConstate> aLEntree = parCode(entree);
        Map<String, ElementConstate> aLaSortie = parCode(sortie);
        if (!aLEntree.keySet().equals(aLaSortie.keySet())) {
            throw new IllegalArgumentException("Les états des lieux d'entrée et de sortie ne portent pas sur les mêmes éléments.");
        }
        MontantFcfa retenues = aLaSortie.values().stream()
                .filter(s -> s.etat() == EtatElement.DEGRADE && aLEntree.get(s.code()).etat() != EtatElement.DEGRADE)
                .map(ElementConstate::retenue)
                .reduce(MontantFcfa.ZERO, MontantFcfa::plus);
        return retenues.depasse(caution) ? MontantFcfa.ZERO : caution.moins(retenues);
    }

    private static Map<String, ElementConstate> parCode(List<ElementConstate> elements) {
        return elements.stream().collect(Collectors.toMap(ElementConstate::code, Function.identity(), (a, b) -> {
            throw new IllegalArgumentException("Élément en double : " + a.code());
        }));
    }
}
