package fr.logecampus.paiement.application;

/** Rappel opérateur sans signature valide : rien n'est lu ni modifié. */
public class SignatureInvalideException extends RuntimeException {
    public SignatureInvalideException() {
        super("Signature de l'opérateur absente ou invalide.");
    }
}
