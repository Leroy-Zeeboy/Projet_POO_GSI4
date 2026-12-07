package fr.logecampus.utilisateur.infrastructure.externe;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import fr.logecampus.utilisateur.domaine.commun.NumeroMasque;
import fr.logecampus.utilisateur.domaine.otp.CanalOtp;
import fr.logecampus.utilisateur.domaine.otp.FinaliteOtp;
import fr.logecampus.utilisateur.domaine.port.EnvoiOtp;

/**
 * Envoi du code (EF-34) : e-mail par SMTP (Mailpit en DEV), SMS simulé tant que la passerelle SMS
 * n'est pas branchée. Le code n'est jamais journalisé et les destinataires sont masqués (AGENTS.md, section 10).
 */
@Component
class EnvoiOtpSmsSimuleEtEmail implements EnvoiOtp {

    private static final Logger LOG = LoggerFactory.getLogger(EnvoiOtpSmsSimuleEtEmail.class);
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Africa/Douala"));

    private final JavaMailSender mail;
    private final String expediteur;

    EnvoiOtpSmsSimuleEtEmail(JavaMailSender mail,
            @Value("${logecampus.otp.expediteur:no-reply@logecampus.cm}") String expediteur) {
        this.mail = mail;
        this.expediteur = expediteur;
    }

    @Override
    public Set<CanalOtp> envoyer(String telephone, String email, String code, FinaliteOtp finalite, Instant expireLe) {
        Set<CanalOtp> canaux = EnumSet.noneOf(CanalOtp.class);
        if (telephone != null && !telephone.isBlank()) {
            canaux.add(CanalOtp.SMS);
            LOG.info("[simulation] SMS OTP {} envoyé au {}", finalite, NumeroMasque.masquer(telephone));
        }
        if (email != null && !email.isBlank() && envoyerEmail(email, code, finalite, expireLe)) {
            canaux.add(CanalOtp.EMAIL);
        }
        return canaux;
    }

    private boolean envoyerEmail(String email, String code, FinaliteOtp finalite, Instant expireLe) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(expediteur);
        message.setTo(email);
        message.setSubject("LogeCampus : votre code de vérification");
        message.setText("Votre code LogeCampus (" + libelle(finalite) + ") : " + code
                + "\nIl expire à " + HEURE.format(expireLe) + ". Ne le communiquez à personne.");
        try {
            mail.send(message);
            return true;
        } catch (MailException e) {
            LOG.warn("E-mail OTP non envoyé : {}", e.getClass().getSimpleName());
            return false;
        }
    }

    private static String libelle(FinaliteOtp finalite) {
        return switch (finalite) {
            case INSCRIPTION -> "inscription";
            case CONNEXION -> "connexion";
            case SIGNATURE_BAIL -> "signature du bail";
        };
    }
}
