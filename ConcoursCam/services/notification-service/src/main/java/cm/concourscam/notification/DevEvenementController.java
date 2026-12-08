package cm.concourscam.notification;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * DÉVELOPPEMENT SEULEMENT. Simule la réception d'un événement Kafka (corps = JSON de l'événement).
 * Existe uniquement si notification.dev.evenements=true (variable NOTIFICATION_DEV_EVENEMENTS).
 * À supprimer, ou à laisser désactivé, quand Kafka sera activé.
 */
@RestController
@RequestMapping("/api/notifications/dev")
@ConditionalOnProperty(name = "notification.dev.evenements", havingValue = "true")
public class DevEvenementController {

    private final EvenementsNotification evenements;

    public DevEvenementController(EvenementsNotification evenements) {
        this.evenements = evenements;
    }

    @PostMapping("/{nom:.+}")
    public ResponseEntity<Void> declencher(@PathVariable String nom, @RequestBody String json) {
        Utilisateur.courant().exiger("agent");
        switch (nom) {
            case "candidature.soumise" -> evenements.surCandidatureSoumise(json);
            case "paiement.confirme" -> evenements.surPaiementConfirme(json);
            case "dossier.valide" -> evenements.surDossierValide(json);
            case "dossier.rejete" -> evenements.dossierRejete(json);
            case "candidat.affecte" -> evenements.surCandidatAffecte(json);
            case "resultats.publies" -> evenements.surResultatsPublies(json);
            default -> throw ApiException.invalide("nom", "Événement inconnu.");
        }
        return ResponseEntity.noContent().build();
    }
}
