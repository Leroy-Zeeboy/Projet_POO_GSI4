package cm.voyagecam.agence.infrastructure.persistence;

import cm.voyagecam.agence.domain.model.Ligne;
import cm.voyagecam.agence.domain.port.LigneRepositoryPort;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public class LigneJpaAdapter implements LigneRepositoryPort {
    private final SpringDataLigneRepo repo;

    public LigneJpaAdapter(SpringDataLigneRepo repo) { this.repo = repo; }

    @Override
    public Ligne sauvegarder(Ligne ligne) { return repo.save(LigneJpaEntity.fromDomain(ligne)).toDomain(); }

    @Override
    public Optional<Ligne> trouverParId(UUID id) { return repo.findById(id).map(LigneJpaEntity::toDomain); }
}
