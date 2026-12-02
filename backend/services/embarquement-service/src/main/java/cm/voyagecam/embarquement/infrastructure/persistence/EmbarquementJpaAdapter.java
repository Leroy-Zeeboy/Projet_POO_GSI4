package cm.voyagecam.embarquement.infrastructure.persistence;

import cm.voyagecam.embarquement.domain.model.*;
import cm.voyagecam.embarquement.domain.port.EmbarquementRepositoryPort;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class EmbarquementJpaAdapter implements EmbarquementRepositoryPort {
    private final SpringDataBilletAutoriseRepo billetRepo;
    private final SpringDataEmbarquementRepo embRepo;
    private final SpringDataManifesteRepo manRepo;

    public EmbarquementJpaAdapter(SpringDataBilletAutoriseRepo billetRepo, SpringDataEmbarquementRepo embRepo, SpringDataManifesteRepo manRepo) {
        this.billetRepo = billetRepo; this.embRepo = embRepo; this.manRepo = manRepo;
    }

    @Override public void sauvegarderBilletAutorise(BilletAutorise b) { billetRepo.save(BilletAutoriseEntity.fromDomain(b)); }
    @Override public Optional<BilletAutorise> trouverBilletAutorise(UUID id) { return billetRepo.findById(id).map(BilletAutoriseEntity::toDomain); }
    @Override public List<BilletAutorise> listerBilletsValides(UUID departId) {
        return billetRepo.findByDepartIdAndAnnuleFalse(departId).stream().map(BilletAutoriseEntity::toDomain).toList();
    }
    @Override public boolean estDejaEmbarque(UUID billetId) { return embRepo.existsByBilletId(billetId); }
    @Override public EmbarquementPassager sauvegarderEmbarquement(EmbarquementPassager p) {
        return embRepo.save(EmbarquementEntity.fromDomain(p)).toDomain();
    }
    @Override public Manifeste chargerManifeste(UUID departId) {
        ManifesteEntity m = manRepo.findById(departId).orElse(new ManifesteEntity(departId, false, null));
        List<EmbarquementPassager> list = embRepo.findByDepartId(departId).stream().map(EmbarquementEntity::toDomain).toList();
        return new Manifeste(departId, m.isCloture(), m.getClotureAt(), list);
    }
    @Override public Manifeste sauvegarderManifeste(Manifeste manifeste) {
        manRepo.save(new ManifesteEntity(manifeste.departId(), manifeste.cloture(), manifeste.clotureAt()));
        return manifeste;
    }
}
