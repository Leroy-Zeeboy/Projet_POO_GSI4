package cm.voyagecam.trajet.infrastructure.persistence;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.trajet.domain.model.Depart;
import cm.voyagecam.trajet.domain.port.DepartRepositoryPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TrajetJpaAdapter implements DepartRepositoryPort {
    private final SpringDataDepartRepo departRepo;
    private final SpringDataSiegeVenduRepo siegeRepo;

    public TrajetJpaAdapter(SpringDataDepartRepo departRepo, SpringDataSiegeVenduRepo siegeRepo) {
        this.departRepo = departRepo;
        this.siegeRepo = siegeRepo;
    }

    @Override
    public Depart sauvegarder(Depart depart) {
        return departRepo.save(DepartJpaEntity.fromDomain(depart)).toDomain();
    }

    @Override
    public Optional<Depart> trouverParId(UUID id) {
        return departRepo.findById(id).map(DepartJpaEntity::toDomain);
    }

    @Override
    public List<Depart> rechercher(String villeDepart, String villeArrivee) {
        return departRepo.findByVilleDepartIgnoreCaseAndVilleArriveeIgnoreCase(villeDepart, villeArrivee)
                .stream().map(DepartJpaEntity::toDomain).toList();
    }

    @Override
    public boolean estSiegeVendu(UUID departId, int numeroSiege) {
        return siegeRepo.existsByDepartIdAndNumeroSiege(departId, numeroSiege);
    }

    @Override
    public void marquerSiegeVendu(UUID departId, int numeroSiege) {
        try {
            siegeRepo.save(new SiegeVenduJpaEntity(UUID.randomUUID(), departId, numeroSiege));
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(409, "SIEGE_DEJA_BLOQUE", "Ce siège vient d'être attribué");
        }
    }
}
