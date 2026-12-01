package cm.voyagecam.paiement.domain.port;
import cm.voyagecam.paiement.domain.model.Paiement;
import java.time.Instant;

public interface PaiementEventPublisherPort {
    void publierPaiementConfirme(Paiement paiement, Instant dateDepart);
}
