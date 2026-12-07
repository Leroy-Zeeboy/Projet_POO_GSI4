package fr.logecampus.notification.domaine;

/** Passerelle SMS (simulée en DEV et TEST). */
public interface PasserelleSms {

    void envoyer(String numero, String texte);
}
