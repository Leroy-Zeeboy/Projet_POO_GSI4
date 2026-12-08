package fr.logecampus.recherche.domaine;

/** Campus de référence (EF-17). Un code inconnu reste accepté (liste susceptible de s'allonger). */
public enum Campus {
    YAOUNDE_1("Yaoundé I Ngoa-Ekellé"),
    DOUALA("Douala"),
    DSCHANG("Dschang"),
    BUEA("Buéa"),
    SOA("Soa");

    private final String libelle;

    Campus(String libelle) {
        this.libelle = libelle;
    }

    public String libelle() {
        return libelle;
    }
}
