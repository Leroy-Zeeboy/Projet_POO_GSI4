package fr.logecampus.notification.infrastructure.envoi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.Masquage;
import fr.logecampus.notification.domaine.PasserelleSms;

/** Passerelle SMS simulée (DEV, TEST) : le SMS est journalisé avec un numéro masqué. */
@Component
class SmsSimule implements PasserelleSms {

    private static final Logger LOG = LoggerFactory.getLogger(SmsSimule.class);

    @Override
    public void envoyer(String numero, String texte) {
        LOG.info("SMS simulé vers {} : {}", Masquage.numero(numero), texte);
    }
}
