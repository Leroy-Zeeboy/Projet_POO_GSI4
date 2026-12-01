package cm.voyagecam.embarquement.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SpringDataManifesteRepo extends JpaRepository<ManifesteEntity, UUID> {}
