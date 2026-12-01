package cm.voyagecam.reservation.infrastructure.persistence;

import cm.voyagecam.reservation.domain.model.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "billets")
public class BilletJpaEntity {
    @Id private UUID id;
    @Column(name = "reservation_id") private UUID reservationId;
    @Column(name = "depart_id") private UUID departId;
    @Column(name = "siege_numero") private int siegeNumero;
    @Column(name = "nom_passager") private String nomPassager;
    @Column(name = "date_depart") private Instant dateDepart;
    @Enumerated(EnumType.STRING) private StatutBillet statut;
    @Column(name = "qr_code") private String qrCode;

    protected BilletJpaEntity() {}

    public BilletJpaEntity(UUID id, UUID reservationId, UUID departId, int siegeNumero, String nomPassager,
                           Instant dateDepart, StatutBillet statut, String qrCode) {
        this.id = id; this.reservationId = reservationId; this.departId = departId; this.siegeNumero = siegeNumero;
        this.nomPassager = nomPassager; this.dateDepart = dateDepart; this.statut = statut; this.qrCode = qrCode;
    }

    public static BilletJpaEntity fromDomain(Billet b) {
        return new BilletJpaEntity(b.getId(), b.getReservationId(), b.getDepartId(), b.getSiegeNumero(),
                b.getNomPassager(), b.getDateDepart(), b.getStatut(), b.getQrCode());
    }

    public Billet toDomain() {
        return new Billet(id, reservationId, departId, siegeNumero, nomPassager, dateDepart, statut, qrCode);
    }
}
