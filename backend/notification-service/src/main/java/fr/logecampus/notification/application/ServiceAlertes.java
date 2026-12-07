package fr.logecampus.notification.application;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import fr.logecampus.notification.domaine.Alerte;
import fr.logecampus.notification.domaine.DepotAlertes;

/** EF-24 : alertes sur les nouvelles annonces ; nombre maximal par étudiant en configuration. */
@Service
public class ServiceAlertes {

    /** Limite atteinte : HTTP 409. */
    public static class LimiteAtteinteException extends RuntimeException {
        LimiteAtteinteException(int limite) {
            super("Vous avez déjà " + limite + " alertes. Supprimez-en une pour en créer une autre.");
        }
    }

    private final DepotAlertes depot;
    private final int maximum;
    private final Clock horloge;

    public ServiceAlertes(DepotAlertes depot, @Value("${logecampus.notification.alertes-max:5}") int maximum,
            Clock horloge) {
        this.depot = depot;
        this.maximum = maximum;
        this.horloge = horloge;
    }

    public Alerte creer(String etudiantId, String campus, String type, Long loyerMaxFcfa) {
        if (depot.deLEtudiant(etudiantId).size() >= maximum) {
            throw new LimiteAtteinteException(maximum);
        }
        Alerte alerte = Alerte.creer(UUID.randomUUID().toString(), etudiantId, campus, type, loyerMaxFcfa,
                horloge.instant());
        depot.enregistrer(alerte);
        return alerte;
    }

    public List<Alerte> lister(String etudiantId) {
        return depot.deLEtudiant(etudiantId);
    }

    public boolean supprimer(String etudiantId, String alerteId) {
        return depot.supprimer(etudiantId, alerteId);
    }
}
