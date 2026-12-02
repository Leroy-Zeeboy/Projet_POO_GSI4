package cm.voyagecam.agence.infrastructure.persistence;

import cm.voyagecam.agence.domain.model.Agence;
import cm.voyagecam.agence.domain.port.AgenceRepositoryPort;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public class AgenceJpaAdapter implements AgenceRepositoryPort {
    private final SpringDataAgenceRepo repo;

    public AgenceJpaAdapter(SpringDataAgenceRepo repo) { this.repo = repo; }

    @Override
    public Agence sauvegarder(Agence agence) { return repo.save(AgenceJpaEntity.fromDomain(agence)).toDomain(); }

    @Override
    public Optional<Agence> trouverParId(UUID id) { return repo.findById(id).map(AgenceJpaEntity::toDomain); }

    @Override
    public List<Agence> listerTout() { return repo.findAll().stream().map(AgenceJpaEntity::toDomain).toList(); }
}
