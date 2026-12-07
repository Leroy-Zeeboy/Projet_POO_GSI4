package fr.logecampus.cite.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import fr.logecampus.cite.application.GestionCandidatures;

/** EF-53, EF-55 : passe périodique qui expire les attributions non acceptées et réaffecte les chambres. */
@Component
@ConditionalOnProperty(name = "logecampus.cite.expiration.active", havingValue = "true", matchIfMissing = true)
class ExpirationAttributions {

    private static final Logger LOG = LoggerFactory.getLogger(ExpirationAttributions.class);
    private final GestionCandidatures candidatures;

    ExpirationAttributions(GestionCandidatures candidatures) {
        this.candidatures = candidatures;
    }

    @Scheduled(fixedDelayString = "${logecampus.cite.expiration.frequence}")
    void expirer() {
        int nombre = candidatures.expirerAttributions();
        if (nombre > 0) {
            LOG.info("{} attribution(s) expirée(s), chambres réaffectées à la liste d'attente", nombre);
        }
    }
}
