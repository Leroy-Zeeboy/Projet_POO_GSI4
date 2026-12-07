package fr.logecampus.cite.domaine.classement;

/** Situation sociale déclarée et justifiée par l'étudiant (critère publié, EF-49). Note sur 100. */
public enum SituationSociale {
    AUCUNE_DIFFICULTE(0),
    DIFFICULTE_MODEREE(50),
    GRANDE_DIFFICULTE(100);

    private final int note;

    SituationSociale(int note) {
        this.note = note;
    }

    public int note() {
        return note;
    }
}
