package cm.voyagecam.paiement.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPaiementRepo extends JpaRepository<PaiementJpaEntity, UUID> {
    Optional<PaiementJpaEntity> findByIdempotencyKey(String idempotencyKey);
}
