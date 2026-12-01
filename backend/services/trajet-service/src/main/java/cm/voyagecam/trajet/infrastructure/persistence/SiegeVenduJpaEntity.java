package cm.voyagecam.trajet.infrastructure.persistence;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "sieges_vendus")
public class SiegeVenduJpaEntity {
    @Id private UUID id;
    @Column(name = "depart_id") private UUID departId;
    @Column(name = "numero_siege") private int numeroSiege;

    protected SiegeVenduJpaEntity() {}

    public SiegeVenduJpaEntity(UUID id, UUID departId, int numeroSiege) {
        this.id = id; this.departId = departId; this.numeroSiege = numeroSiege;
    }

    public UUID getDepartId() { return departId; }
    public int getNumeroSiege() { return numeroSiege; }
}
