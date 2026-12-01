package cm.voyagecam.reservation.infrastructure.persistence;

import cm.voyagecam.reservation.domain.model.Billet;
import cm.voyagecam.reservation.domain.port.BilletRepositoryPort;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BilletJpaAdapter implements BilletRepositoryPort {
    private final SpringDataBilletRepo repo;
    public BilletJpaAdapter(SpringDataBilletRepo repo) { this.repo = repo; }
    @Override public Billet sauvegarder(Billet b) { return repo.save(BilletJpaEntity.fromDomain(b)).toDomain(); }
    @Override public Optional<Billet> trouverParId(UUID id) { return repo.findById(id).map(BilletJpaEntity::toDomain); }
}
