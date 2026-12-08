package cm.santeconnect.facturation.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "factures")
public class FactureEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long patientId;
    private Long consultationId;
    private BigDecimal montantTotal;
    private BigDecimal montantPaye = BigDecimal.ZERO;
    private String statut = "EN_ATTENTE";

    protected FactureEntity() {}

    public FactureEntity(Long patientId, Long consultationId, BigDecimal montantTotal) {
        this.patientId = patientId;
        this.consultationId = consultationId;
        this.montantTotal = montantTotal;
    }

    public Long getId() { return id; }
    public Long getPatientId() { return patientId; }
    public Long getConsultationId() { return consultationId; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public String getStatut() { return statut; }
}
