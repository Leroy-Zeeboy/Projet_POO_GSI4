package cm.voyagecam.paiement.infrastructure.persistence;

import cm.voyagecam.paiement.domain.model.*;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "paiements")
public class PaiementJpaEntity {
    @Id private UUID id;
    @Column(name = "reservation_id") private UUID reservationId;
    @Column(name = "montant_fcfa") private int montantFcfa;
    @Enumerated(EnumType.STRING) private ModePaiement mode;
    @Enumerated(EnumType.STRING) private StatutPaiement statut;
    @Column(name = "idempotency_key") private String idempotencyKey;
    @Column(name = "reference_externe") private String referenceExterne;
    @Column(name = "created_at") private Instant createdAt;

    protected PaiementJpaEntity() {}

    public PaiementJpaEntity(UUID id, UUID reservationId, int montantFcfa, ModePaiement mode,
                             StatutPaiement statut, String idempotencyKey, String referenceExterne, Instant createdAt) {
        this.id = id; this.reservationId = reservationId; this.montantFcfa = montantFcfa;
        this.mode = mode; this.statut = statut; this.idempotencyKey = idempotencyKey;
        this.referenceExterne = referenceExterne; this.createdAt = createdAt;
    }

    public static PaiementJpaEntity fromDomain(Paiement p) {
        return new PaiementJpaEntity(p.id(), p.reservationId(), p.montantFcfa(), p.mode(),
                p.statut(), p.idempotencyKey(), p.referenceExterne(), p.createdAt());
    }

    public Paiement toDomain() {
        return new Paiement(id, reservationId, montantFcfa, mode, statut, idempotencyKey, referenceExterne, createdAt);
    }
}
