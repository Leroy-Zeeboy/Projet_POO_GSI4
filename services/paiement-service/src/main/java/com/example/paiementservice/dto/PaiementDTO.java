package com.example.paiementservice.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PaiementDTO {

    private Long id;
    private String reference;
    private BigDecimal montant;
    private String devise;
    private LocalDate datePaiement;
    private String citoyenId;
    private String statut;
    private String modePaiement;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PaiementDTO() {}

    public PaiementDTO(Long id, String reference, BigDecimal montant, String devise,
                       LocalDate datePaiement, String citoyenId, String statut,
                       String modePaiement, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.reference = reference;
        this.montant = montant;
        this.devise = devise;
        this.datePaiement = datePaiement;
        this.citoyenId = citoyenId;
        this.statut = statut;
        this.modePaiement = modePaiement;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }

    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate datePaiement) { this.datePaiement = datePaiement; }

    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}