package fr.logecampus.notification.application;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import fr.logecampus.notification.domaine.AnnuaireContacts;
import fr.logecampus.notification.domaine.AppareilsPush;
import fr.logecampus.notification.domaine.Coordonnees;
import fr.logecampus.notification.domaine.MessageAEnvoyer;
import fr.logecampus.notification.domaine.PasserelleSms;
import fr.logecampus.notification.domaine.ServiceEmail;
import fr.logecampus.notification.domaine.ServicePush;

/**
 * Envoi effectif d'une tâche de la file « notifications.envoi ». Une exception remonte au consommateur
 * RabbitMQ, qui réessaie (3 tentatives) puis range le message dans la file d'erreurs.
 * Un destinataire sans coordonnée pour le canal est ignoré : ce n'est pas une erreur d'envoi.
 */
@Service
public class EnvoiNotifications {

    private static final Logger LOG = LoggerFactory.getLogger(EnvoiNotifications.class);

    private final AnnuaireContacts annuaire;
    private final AppareilsPush appareils;
    private final PasserelleSms sms;
    private final ServiceEmail email;
    private final ServicePush push;

    public EnvoiNotifications(AnnuaireContacts annuaire, AppareilsPush appareils, PasserelleSms sms,
            ServiceEmail email, ServicePush push) {
        this.annuaire = annuaire;
        this.appareils = appareils;
        this.sms = sms;
        this.email = email;
        this.push = push;
    }

    public void envoyer(MessageAEnvoyer m) {
        switch (m.canal()) {
            case SMS -> annuaire.coordonnees(m.destinataireId())
                    .flatMap(Coordonnees::numeroSms)
                    .ifPresentOrElse(numero -> sms.envoyer(numero, m.titre() + " : " + m.message()),
                            () -> ignore(m));
            case EMAIL -> annuaire.coordonnees(m.destinataireId())
                    .flatMap(Coordonnees::adresseEmail)
                    .ifPresentOrElse(adresse -> email.envoyer(adresse, "LogeCampus — " + m.titre(), m.message()),
                            () -> ignore(m));
            case PUSH -> {
                Set<String> jetons = appareils.jetons(m.destinataireId());
                if (jetons.isEmpty()) {
                    ignore(m);
                } else {
                    push.envoyer(jetons, m.titre(), m.message());
                }
            }
        }
    }

    private static void ignore(MessageAEnvoyer m) {
        LOG.info("Notification {} : aucune coordonnée {} pour le destinataire, envoi ignoré",
                m.notificationId(), m.canal());
    }
}
