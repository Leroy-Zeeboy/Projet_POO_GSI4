package cm.voyagecam.reservation.infrastructure.persistence;

import cm.voyagecam.reservation.domain.model.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reservations")
public class ReservationJpaEntity {
    @Id private UUID id;
    @Column(name = "depart_id") private UUID departId;
    @Column(name = "siege_numero") private int siegeNumero;
    @Column(name = "passager_id") private UUID passagerId;
    @Column(name = "nom_passager") private String nomPassager;
    @Column(name = "montant_fcfa") private int montantFcfa;
    @Enumerated(EnumType.STRING) private StatutReservation statut;
    @Column(name = "expire_at") private Instant expireAt;
    @Column(name = "created_at") private Instant createdAt;

    protected ReservationJpaEntity() {}

    public ReservationJpaEntity(UUID id, UUID departId, int siegeNumero, UUID passagerId, String nomPassager,
                                int montantFcfa, StatutReservation statut, Instant expireAt, Instant createdAt) {
        this.id = id; this.departId = departId; this.siegeNumero = siegeNumero; this.passagerId = passagerId;
        this.nomPassager = nomPassager; this.montantFcfa = montantFcfa; this.statut = statut;
        this.expireAt = expireAt; this.createdAt = createdAt;
    }

    public static ReservationJpaEntity fromDomain(Reservation r) {
        return new ReservationJpaEntity(r.id(), r.departId(), r.siegeNumero(), r.passagerId(), r.nomPassager(),
                r.montantFcfa(), r.statut(), r.expireAt(), r.createdAt());
    }

    public Reservation toDomain() {
        return new Reservation(id, departId, siegeNumero, passagerId, nomPassager, montantFcfa, statut, expireAt, createdAt);
    }
}
