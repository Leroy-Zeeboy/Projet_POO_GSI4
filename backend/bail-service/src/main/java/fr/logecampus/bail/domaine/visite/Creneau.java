package fr.logecampus.bail.domaine.visite;

/** Créneaux de visite (EF-25). Le code d'événement suit le schéma visite.demandee v1. */
public enum Creneau {
    H09_11("9H_11H"),
    H11_13("11H_13H"),
    H14_16("14H_16H"),
    H16_18("16H_18H");

    private final String codeEvenement;

    Creneau(String codeEvenement) {
        this.codeEvenement = codeEvenement;
    }

    public String codeEvenement() {
        return codeEvenement;
    }
}
