package cm.voyagecam.embarquement.infrastructure.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SpringDataBilletAutoriseRepo extends JpaRepository<BilletAutoriseEntity, UUID> {
    List<BilletAutoriseEntity> findByDepartIdAndAnnuleFalse(UUID departId);
}
