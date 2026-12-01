package cm.voyagecam.reservation.infrastructure.persistence;

import cm.voyagecam.reservation.domain.model.Reservation;
import cm.voyagecam.reservation.domain.port.ReservationRepositoryPort;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ReservationJpaAdapter implements ReservationRepositoryPort {
    private final SpringDataReservationRepo repo;
    public ReservationJpaAdapter(SpringDataReservationRepo repo) { this.repo = repo; }
    @Override public Reservation sauvegarder(Reservation r) { return repo.save(ReservationJpaEntity.fromDomain(r)).toDomain(); }
    @Override public Optional<Reservation> trouverParId(UUID id) { return repo.findById(id).map(ReservationJpaEntity::toDomain); }
}
