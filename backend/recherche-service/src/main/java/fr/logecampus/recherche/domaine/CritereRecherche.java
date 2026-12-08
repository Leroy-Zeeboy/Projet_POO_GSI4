package fr.logecampus.recherche.domaine;

import java.util.Set;

/**
 * Filtres du catalogue (EF-17, EF-18, EF-22). Les équipements ne sont acceptés que pour les inscrits.
 *
 * @param budgetMax budget en FCFA, exprimé dans la période choisie
 */
public record CritereRecherche(String campus, String type, Long budgetMax, Periode periode, Integer distanceMax,
        Boolean disponible, Set<String> equipements, Tri tri) {

    public CritereRecherche {
        periode = periode == null ? Periode.MOIS : periode;
        tri = tri == null ? Tri.PERTINENCE : tri;
        equipements = equipements == null ? Set.of() : Set.copyOf(equipements);
        if (budgetMax != null && budgetMax < 0 || distanceMax != null && distanceMax < 0) {
            throw new IllegalArgumentException("Le budget et la distance ne peuvent pas être négatifs.");
        }
    }

    /** Loyer mensuel maximal équivalent : loyer annuel = mensuel × 12, donc budget annuel / 12 arrondi vers le bas. */
    public Long loyerMensuelMax() {
        if (budgetMax == null) {
            return null;
        }
        return periode == Periode.ANNEE ? budgetMax / 12 : budgetMax;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String campus;
        private String type;
        private Long budgetMax;
        private Periode periode;
        private Integer distanceMax;
        private Boolean disponible;
        private Set<String> equipements;
        private Tri tri;

        public Builder campus(String v) { campus = v; return this; }
        public Builder type(String v) { type = v; return this; }
        public Builder budgetMax(Long v) { budgetMax = v; return this; }
        public Builder periode(Periode v) { periode = v; return this; }
        public Builder distanceMax(Integer v) { distanceMax = v; return this; }
        public Builder disponible(Boolean v) { disponible = v; return this; }
        public Builder equipements(Set<String> v) { equipements = v; return this; }
        public Builder tri(Tri v) { tri = v; return this; }

        public CritereRecherche build() {
            return new CritereRecherche(campus, type, budgetMax, periode, distanceMax, disponible, equipements, tri);
        }
    }
}
