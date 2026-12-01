package cm.voyagecam.agence.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SpringDataAgenceRepo extends JpaRepository<AgenceJpaEntity, UUID> {}
