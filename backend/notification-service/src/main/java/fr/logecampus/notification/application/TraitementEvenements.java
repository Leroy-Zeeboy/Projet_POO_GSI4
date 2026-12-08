package fr.logecampus.notification.application;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import fr.logecampus.notification.domaine.Alerte;
import fr.logecampus.notification.domaine.Canal;
import fr.logecampus.notification.domaine.CentreNotifications;
import fr.logecampus.notification.domaine.DepotAlertes;
import fr.logecampus.notification.domaine.DepotPreferences;
import fr.logecampus.notification.domaine.EvenementsTraites;
import fr.logecampus.notification.domaine.FileEnvoi;
import fr.logecampus.notification.domaine.MessageAEnvoyer;
import fr.logecampus.notification.domaine.Notification;
import fr.logecampus.notification.domaine.NotificationARediger;
import fr.logecampus.notification.domaine.Redaction;

/**
 * Abonnement aux événements (EF-47, EF-62) : idempotent sur l'eventId, chaque notification est
 * rangée dans le centre (EF-63) puis une tâche par canal autorisé est déposée dans « notifications.envoi ».
 */
@Service
public class TraitementEvenements {

    private static final Logger LOG = LoggerFactory.getLogger(TraitementEvenements.class);

    private final EvenementsTraites evenementsTraites;
    private final CentreNotifications centre;
    private final DepotPreferences preferences;
    private final FileEnvoi file;
    private final DepotAlertes alertes;
    private final Clock horloge;

    public TraitementEvenements(EvenementsTraites evenementsTraites, CentreNotifications centre,
            DepotPreferences preferences, FileEnvoi file, DepotAlertes alertes, Clock horloge) {
        this.evenementsTraites = evenementsTraites;
        this.centre = centre;
        this.preferences = preferences;
        this.file = file;
        this.alertes = alertes;
        this.horloge = horloge;
    }

    public void traiter(String eventId, String topic, Map<String, Object> payload) {
        if (evenementsTraites.dejaTraite(eventId)) {
            LOG.debug("Événement {} déjà traité, ignoré", eventId);
            return;
        }
        List<NotificationARediger> redigees = new ArrayList<>(Redaction.rediger(topic, payload));
        if ("annonce.publiee".equals(topic)) {
            // EF-24 : une seule notification par étudiant, même si plusieurs de ses alertes correspondent.
            alertes.toutes().stream().filter(a -> a.correspond(payload)).map(Alerte::etudiantId).distinct()
                    .forEach(etudiant -> redigees.add(Redaction.alerte(etudiant, payload)));
        }
        if (redigees.isEmpty()) {
            LOG.debug("Aucun destinataire pour l'événement {} ({})", eventId, topic);
        }
        for (NotificationARediger r : redigees) {
            // Identifiant déterministe : un rejeu ne crée pas de doublon dans le centre.
            String id = UUID.nameUUIDFromBytes((eventId + "/" + r.destinataireId()).getBytes(StandardCharsets.UTF_8))
                    .toString();
            centre.ajouter(new Notification(id, r.destinataireId(), r.type(), r.titre(), r.message(),
                    horloge.instant(), false));
            for (Canal canal : preferences.lire(r.destinataireId()).canauxPour(r.type())) {
                file.deposer(new MessageAEnvoyer(id, r.destinataireId(), canal, r.titre(), r.message()));
            }
        }
        evenementsTraites.marquer(eventId);
    }
}
