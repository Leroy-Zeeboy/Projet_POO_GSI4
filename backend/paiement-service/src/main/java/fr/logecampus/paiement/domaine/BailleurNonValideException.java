package fr.logecampus.paiement.domaine;

/** Compte bailleur non validé ou suspendu (RG-10). */
public class BailleurNonValideException extends RuntimeException {
    public BailleurNonValideException() {
        super("Votre compte bailleur n'est pas validé : retrait impossible.");
    }
}
