package cm.voyagecam.trajet.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SpringDataSiegeVenduRepo extends JpaRepository<SiegeVenduJpaEntity, UUID> {
    boolean existsByDepartIdAndNumeroSiege(UUID departId, int numeroSiege);
}
