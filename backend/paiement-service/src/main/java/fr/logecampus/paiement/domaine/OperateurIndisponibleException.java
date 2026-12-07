package fr.logecampus.paiement.domaine;

/** L'opérateur n'a pas accepté la demande : rien n'est encaissé, l'utilisateur peut réessayer. */
public class OperateurIndisponibleException extends RuntimeException {
    public OperateurIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
