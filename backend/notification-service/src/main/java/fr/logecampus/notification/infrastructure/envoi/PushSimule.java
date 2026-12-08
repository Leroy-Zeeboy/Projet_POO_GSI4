package fr.logecampus.notification.infrastructure.envoi;

import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import fr.logecampus.notification.domaine.ServicePush;

/** Push simulé (DEV, TEST) : aucun envoi vers Expo, seule une trace sans jeton. */
@Component
class PushSimule implements ServicePush {

    private static final Logger LOG = LoggerFactory.getLogger(PushSimule.class);

    @Override
    public void envoyer(Set<String> jetons, String titre, String texte) {
        LOG.info("Push simulé vers {} appareil(s) : {} — {}", jetons.size(), titre, texte);
    }
}
