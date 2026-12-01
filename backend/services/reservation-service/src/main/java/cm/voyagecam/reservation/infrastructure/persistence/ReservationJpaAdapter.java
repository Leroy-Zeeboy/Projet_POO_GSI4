package cm.voyagecam.reservation.infrastructure.persistence;

import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.domain.port.ReservationRepositoryPort;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ReservationJpaAdapter implements ReservationRepositoryPort {
    private final SpringDataReservationRepo resRepo;
    private final SpringDataBilletRepo billetRepo;

    public ReservationJpaAdapter(SpringDataReservationRepo resRepo, SpringDataBilletRepo billetRepo) {
        this.resRepo = resRepo;
        this.billetRepo = billetRepo;
    }

    @Override
    public Reservation sauvegarder(Reservation r) {
        return resRepo.save(ReservationJpaEntity.fromDomain(r)).toDomain();
    }

    @Override
    public Optional<Reservation> trouverReservation(UUID id) {
        return resRepo.findById(id).map(ReservationJpaEntity::toDomain);
    }

    @Override
    public Billet sauvegarderBillet(Billet b) {
        return billetRepo.save(BilletJpaEntity.fromDomain(b)).toDomain();
    }

    @Override
    public Optional<Billet> trouverBillet(UUID id) {
        return billetRepo.findById(id).map(BilletJpaEntity::toDomain);
    }
}
