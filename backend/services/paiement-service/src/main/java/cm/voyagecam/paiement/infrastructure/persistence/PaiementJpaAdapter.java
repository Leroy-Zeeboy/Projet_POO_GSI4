package cm.voyagecam.paiement.infrastructure.persistence;

import cm.voyagecam.paiement.domain.model.Paiement;
import cm.voyagecam.paiement.domain.port.PaiementRepositoryPort;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PaiementJpaAdapter implements PaiementRepositoryPort {
    private final SpringDataPaiementRepo repo;

    public PaiementJpaAdapter(SpringDataPaiementRepo repo) { this.repo = repo; }

    @Override
    public Paiement sauvegarder(Paiement paiement) {
        return repo.save(PaiementJpaEntity.fromDomain(paiement)).toDomain();
    }

    @Override
    public Optional<Paiement> trouverParId(UUID id) {
        return repo.findById(id).map(PaiementJpaEntity::toDomain);
    }

    @Override
    public Optional<Paiement> trouverParIdempotencyKey(String key) {
        return repo.findByIdempotencyKey(key).map(PaiementJpaEntity::toDomain);
    }
}
