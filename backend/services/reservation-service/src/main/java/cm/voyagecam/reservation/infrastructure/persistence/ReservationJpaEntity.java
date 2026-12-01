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
    @Column(name = "passager_nom") private String passagerNom;
    @Column(name = "passager_telephone") private String passagerTelephone;
    @Column(name = "montant_fcfa") private int montantFcfa;
    @Column(name = "date_depart") private Instant dateDepart;
    @Enumerated(EnumType.STRING) private StatutReservation statut;

    protected ReservationJpaEntity() {}

    public ReservationJpaEntity(UUID id, UUID departId, int siegeNumero, String passagerNom, String passagerTelephone,
                                int montantFcfa, Instant dateDepart, StatutReservation statut) {
        this.id = id; this.departId = departId; this.siegeNumero = siegeNumero; this.passagerNom = passagerNom;
        this.passagerTelephone = passagerTelephone; this.montantFcfa = montantFcfa; this.dateDepart = dateDepart; this.statut = statut;
    }

    public static ReservationJpaEntity fromDomain(Reservation r) {
        return new ReservationJpaEntity(r.id(), r.departId(), r.siegeNumero(), r.passagerNom(),
                r.passagerTelephone(), r.montantFcfa(), r.dateDepart(), r.statut());
    }

    public Reservation toDomain() {
        return new Reservation(id, departId, siegeNumero, passagerNom, passagerTelephone, montantFcfa, dateDepart, statut);
    }
}
