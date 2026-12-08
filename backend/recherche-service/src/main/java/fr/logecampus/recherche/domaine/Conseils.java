package fr.logecampus.recherche.domaine;

import java.util.ArrayList;
import java.util.List;

/** EF-19 : quand rien ne correspond, proposer d'augmenter le budget ou de changer de type (et d'élargir les filtres utilisés). */
public final class Conseils {

    private Conseils() {
    }

    public static List<Conseil> pour(CritereRecherche c, long total) {
        List<Conseil> conseils = new ArrayList<>();
        if (total > 0) {
            return conseils;
        }
        conseils.add(Conseil.AUGMENTER_BUDGET);
        conseils.add(Conseil.CHANGER_TYPE);
        if (c.distanceMax() != null) {
            conseils.add(Conseil.ELARGIR_DISTANCE);
        }
        if (!c.equipements().isEmpty()) {
            conseils.add(Conseil.RETIRER_EQUIPEMENTS);
        }
        return conseils;
    }
}
