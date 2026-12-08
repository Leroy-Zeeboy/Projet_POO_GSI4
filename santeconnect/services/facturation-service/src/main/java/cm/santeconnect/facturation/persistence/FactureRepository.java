package cm.santeconnect.facturation.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactureRepository extends JpaRepository<FactureEntity, Long> {
    List<FactureEntity> findByPatientId(Long patientId);
}
