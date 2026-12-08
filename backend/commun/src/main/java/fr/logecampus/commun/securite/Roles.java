package fr.logecampus.commun.securite;

/** Rôles Keycloak du royaume « logecampus ». */
public final class Roles {

    public static final String ETUDIANT = "ETUDIANT";
    public static final String ETUDIANT_INSCRIT = "ETUDIANT_INSCRIT";
    public static final String BAILLEUR = "BAILLEUR";
    public static final String GESTIONNAIRE_CITE = "GESTIONNAIRE_CITE";
    public static final String ADMIN = "ADMIN";
    /** Compte de service (client confidentiel Keycloak) pour les appels internes /interne/**. */
    public static final String SERVICE = "SERVICE";

    private Roles() {
    }
}
