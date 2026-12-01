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
    @Column(name = "passager_nom") private String passagerNom;
    @Column(name = "passager_telephone") private String passagerTelephone;
    @Column(name = "montant_fcfa") private int montantFcfa;
    @Column(name = "date_depart") private Instant dateDepart;
    @Enumerated(EnumType.STRING) private StatutBillet statut;
    @Column(name = "qr_contenu") private String qrContenu;

    protected BilletJpaEntity() {}

    public BilletJpaEntity(UUID id, UUID reservationId, UUID departId, int siegeNumero, String passagerNom,
                           String passagerTelephone, int montantFcfa, Instant dateDepart, StatutBillet statut, String qrContenu) {
        this.id = id; this.reservationId = reservationId; this.departId = departId; this.siegeNumero = siegeNumero;
        this.passagerNom = passagerNom; this.passagerTelephone = passagerTelephone; this.montantFcfa = montantFcfa;
        this.dateDepart = dateDepart; this.statut = statut; this.qrContenu = qrContenu;
    }

    public static BilletJpaEntity fromDomain(Billet b) {
        return new BilletJpaEntity(b.id(), b.reservationId(), b.departId(), b.siegeNumero(), b.passagerNom(),
                b.passagerTelephone(), b.montantFcfa(), b.dateDepart(), b.statut(), b.qrContenu());
    }

    public Billet toDomain() {
        return new Billet(id, reservationId, departId, siegeNumero, passagerNom, passagerTelephone,
                montantFcfa, dateDepart, statut, qrContenu);
    }
}
