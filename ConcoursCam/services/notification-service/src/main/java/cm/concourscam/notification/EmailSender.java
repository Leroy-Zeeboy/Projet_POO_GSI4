package cm.concourscam.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Envoi d'e-mails. Si SPRING_MAIL_HOST est défini (voir .env.local), l'e-mail part réellement par SMTP.
 * Sinon on écrit seulement dans les logs, rien ne part.
 */
@Component
public class EmailSender {

    private static final Logger LOG = LoggerFactory.getLogger(EmailSender.class);

    private final ObjectProvider<JavaMailSender> envoyeur;
    private final String expediteur;

    public EmailSender(ObjectProvider<JavaMailSender> envoyeur,
                       @Value("${spring.mail.username:}") String expediteur) {
        this.envoyeur = envoyeur;
        this.expediteur = expediteur;
    }

    public ResultatEnvoi envoyer(String adresse, String message) {
        JavaMailSender s = envoyeur.getIfAvailable();
        if (s == null) {
            LOG.info("E-MAIL (simulé) vers {} : {}", adresse, message);
            return ResultatEnvoi.succes();
        }
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            if (expediteur != null && !expediteur.isBlank()) m.setFrom(expediteur);
            m.setTo(adresse);
            m.setSubject("ConcoursCam");
            m.setText(message);
            s.send(m);
            LOG.info("E-MAIL envoyé vers {}", adresse);
            return ResultatEnvoi.succes();
        } catch (Exception e) {
            LOG.warn("E-MAIL non envoyé vers {} : {}", adresse, e.getMessage());
            return ResultatEnvoi.echec("e-mail non envoyé : " + e.getMessage());
        }
    }
}
