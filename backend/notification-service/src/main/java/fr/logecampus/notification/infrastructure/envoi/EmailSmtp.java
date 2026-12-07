package fr.logecampus.notification.infrastructure.envoi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.ServiceEmail;

/** E-mails par SMTP (Mailpit en DEV et TEST, http://localhost:8025). */
@Component
class EmailSmtp implements ServiceEmail {

    private final JavaMailSender smtp;
    private final String expediteur;

    EmailSmtp(JavaMailSender smtp, @Value("${logecampus.notification.expediteur}") String expediteur) {
        this.smtp = smtp;
        this.expediteur = expediteur;
    }

    @Override
    public void envoyer(String adresse, String sujet, String texte) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(expediteur);
        message.setTo(adresse);
        message.setSubject(sujet);
        message.setText(texte);
        smtp.send(message);
    }
}
