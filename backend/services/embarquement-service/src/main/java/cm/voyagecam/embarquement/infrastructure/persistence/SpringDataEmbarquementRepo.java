package cm.voyagecam.embarquement.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SpringDataEmbarquementRepo extends JpaRepository<EmbarquementEntity, UUID> {
    boolean existsByBilletId(UUID billetId);
    List<EmbarquementEntity> findByDepartId(UUID departId);
}
