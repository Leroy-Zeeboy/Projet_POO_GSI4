package fr.logecampus.notification.domaine;

/** Envoi d'e-mails (SMTP ; Mailpit en DEV et TEST). */
public interface ServiceEmail {

    void envoyer(String adresse, String sujet, String texte);
}
