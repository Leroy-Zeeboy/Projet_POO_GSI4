package com.example.etatCivilPlus.paiement.domain.model;

import com.example.etatCivilPlus.paiement.enums.PaiementStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "demandes_copie", indexes = @Index(name = "uk_callback_id", columnList = "callback_id", unique = true))
public class DemandeCopie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String citoyenId;

    @Column(nullable = false)
    private String acteId;

    @Column(nullable = false)
    private String typeCopie;

    @Column(nullable = false)
    private String modeRetrait;

    @Column(nullable = false)
    private String operateur;

    @Column(nullable = false)
    private BigDecimal montant;

    @Column(nullable = false)
    private String statut = PaiementStatus.EN_ATTENTE.name();

    @Column(length = 100)
    private String email;

    @Column(length = 30)
    private String telephone;

    @Column(name = "callback_id", unique = true)
    private String callbackId;

    @Column(name = "date_transaction")
    private LocalDateTime dateTransaction;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public DemandeCopie() {}

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (statut == null) statut = PaiementStatus.EN_ATTENTE.name();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }
    public String getActeId() { return acteId; }
    public void setActeId(String acteId) { this.acteId = acteId; }
    public String getTypeCopie() { return typeCopie; }
    public void setTypeCopie(String typeCopie) { this.typeCopie = typeCopie; }
    public String getModeRetrait() { return modeRetrait; }
    public void setModeRetrait(String modeRetrait) { this.modeRetrait = modeRetrait; }
    public String getOperateur() { return operateur; }
    public void setOperateur(String operateur) { this.operateur = operateur; }
    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getCallbackId() { return callbackId; }
    public void setCallbackId(String callbackId) { this.callbackId = callbackId; }
    public LocalDateTime getDateTransaction() { return dateTransaction; }
    public void setDateTransaction(LocalDateTime dateTransaction) { this.dateTransaction = dateTransaction; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
