package cm.voyagecam.embarquement.infrastructure.persistence;

import cm.voyagecam.embarquement.domain.model.BilletAutorise;
import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "billets_autorises")
public class BilletAutoriseEntity {
    @Id @Column(name = "billet_id") private UUID billetId;
    @Column(name = "depart_id") private UUID departId;
    @Column(name = "siege_numero") private int siegeNumero;
    @Column(name = "nom_passager") private String nomPassager;
    @Column(name = "qr_code") private String qrCode;
    private boolean annule;

    protected BilletAutoriseEntity() {}
    public BilletAutoriseEntity(UUID billetId, UUID departId, int siegeNumero, String nomPassager, String qrCode, boolean annule) {
        this.billetId = billetId; this.departId = departId; this.siegeNumero = siegeNumero;
        this.nomPassager = nomPassager; this.qrCode = qrCode; this.annule = annule;
    }
    public static BilletAutoriseEntity fromDomain(BilletAutorise b) {
        return new BilletAutoriseEntity(b.billetId(), b.departId(), b.siegeNumero(), b.nomPassager(), b.qrCode(), b.annule());
    }
    public BilletAutorise toDomain() { return new BilletAutorise(billetId, departId, siegeNumero, nomPassager, qrCode, annule); }
}
