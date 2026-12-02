package cm.voyagecam.embarquement.infrastructure.persistence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "manifestes")
public class ManifesteEntity {
    @Id @Column(name = "depart_id") private UUID departId;
    private boolean cloture;
    @Column(name = "cloture_at") private Instant clotureAt;

    protected ManifesteEntity() {}
    public ManifesteEntity(UUID departId, boolean cloture, Instant clotureAt) {
        this.departId = departId; this.cloture = cloture; this.clotureAt = clotureAt;
    }
    public UUID getDepartId() { return departId; }
    public boolean isCloture() { return cloture; }
    public Instant getClotureAt() { return clotureAt; }
}
