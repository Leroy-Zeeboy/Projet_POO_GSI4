package fr.logecampus.cite.domaine.classement;

/**
 * Poids entiers des trois critères publiés (RG-14), lus dans la configuration (EF-61)
 * puis figés dans la session à sa création.
 */
public record Ponderations(int inscriptionActive, int eloignement, int situationSociale) {

    public Ponderations {
        if (inscriptionActive < 0 || eloignement < 0 || situationSociale < 0) {
            throw new IllegalArgumentException("Une pondération ne peut pas être négative.");
        }
        if (inscriptionActive + eloignement + situationSociale == 0) {
            throw new IllegalArgumentException("Au moins une pondération doit être positive.");
        }
    }
}
