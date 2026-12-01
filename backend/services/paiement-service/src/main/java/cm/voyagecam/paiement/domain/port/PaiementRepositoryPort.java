package cm.voyagecam.paiement.domain.port;
import cm.voyagecam.paiement.domain.model.Paiement;
import java.util.Optional;
import java.util.UUID;

public interface PaiementRepositoryPort {
    Paiement sauvegarder(Paiement paiement);
    Optional<Paiement> trouverParId(UUID id);
    Optional<Paiement> trouverParIdempotencyKey(String key);
}
