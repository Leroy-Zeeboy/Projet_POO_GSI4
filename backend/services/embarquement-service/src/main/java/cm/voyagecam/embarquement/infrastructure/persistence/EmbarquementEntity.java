package cm.voyagecam.embarquement.infrastructure.persistence;

import cm.voyagecam.embarquement.domain.model.EmbarquementPassager;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "embarquements")
public class EmbarquementEntity {
    @Id private UUID id;
    @Column(name = "depart_id") private UUID departId;
    @Column(name = "billet_id") private UUID billetId;
    @Column(name = "siege_numero") private int siegeNumero;
    @Column(name = "nom_passager") private String nomPassager;
    @Column(name = "numero_cni") private String numeroCni;
    @Column(name = "contact_urgence") private String contactUrgence;
    @Column(name = "scanne_at") private Instant scanneAt;

    protected EmbarquementEntity() {}
    public EmbarquementEntity(UUID id, UUID departId, UUID billetId, int siegeNumero, String nomPassager,
                              String numeroCni, String contactUrgence, Instant scanneAt) {
        this.id = id; this.departId = departId; this.billetId = billetId; this.siegeNumero = siegeNumero;
        this.nomPassager = nomPassager; this.numeroCni = numeroCni; this.contactUrgence = contactUrgence; this.scanneAt = scanneAt;
    }
    public static EmbarquementEntity fromDomain(EmbarquementPassager p) {
        return new EmbarquementEntity(p.id(), p.departId(), p.billetId(), p.siegeNumero(),
                p.nomPassager(), p.numeroCni(), p.contactUrgence(), p.scanneAt());
    }
    public EmbarquementPassager toDomain() {
        return new EmbarquementPassager(id, departId, billetId, siegeNumero, nomPassager, numeroCni, contactUrgence, scanneAt);
    }
}
